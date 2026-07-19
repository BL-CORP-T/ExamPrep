package ru.examprep.examprep.data.repository

import android.content.Context
import ru.examprep.examprep.data.local.dao.AchievementDao
import ru.examprep.examprep.data.local.dao.ExamVariantDao
import ru.examprep.examprep.data.local.dao.UnlockedAchievementDao
import ru.examprep.examprep.data.local.dao.UserAnswerDao
import ru.examprep.examprep.data.local.entity.UnlockedAchievementEntity
import ru.examprep.examprep.domain.model.Achievement
import ru.examprep.examprep.domain.model.Subject
import ru.examprep.examprep.domain.model.Topic
import ru.examprep.examprep.notifications.NotificationHelper
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Считает "живой" прогресс по темам/предметам и достижения на основе того, что пользователь реально отвечал.
 * Ничего не хранит для прогресса тем/предметов (пересчитывается каждый раз),
 * но ЗАПОМИНАЕТ факт разблокировки достижения (unlocked_achievements) —
 * во-первых, чтобы достижение не гасло при ухудшении текущих метрик
 * (например, обрыв стрика), во-вторых, чтобы не слать повторное
 * уведомление о том же самом достижении.
 */
class ProgressCalculator(
    private val questionRepository: QuestionRepository,
    private val progressRepository: ProgressRepository,
    private val subjectRepository: SubjectRepository,
    private val examVariantDao: ExamVariantDao,
    private val userAnswerDao: UserAnswerDao,
    private val achievementDao: AchievementDao,
    private val unlockedAchievementDao: UnlockedAchievementDao,
    private val appContext: Context
) {
    /** Прогресс по одной теме это доля заданий темы, отвеченных верно (по последней попытке). */
    suspend fun topicProgress(topic: Topic): Topic {
        val questions = questionRepository.getQuestionsForTopic(topic.id)
        if (questions.isEmpty()) return topic.copy(progressPercent = 0)
        val latest = progressRepository.getLatestAnswers(questions.map { it.id })
        val correct = latest.values.count { it.isCorrect }
        return topic.copy(progressPercent = (correct * 100) / questions.size)
    }

    suspend fun topicsProgress(topics: List<Topic>): List<Topic> = topics.map { topicProgress(it) }

    /** Прогресс предмета это среднее по прогрессу всех его тем. */
    suspend fun subjectProgress(subject: Subject): Subject {
        val topics = subjectRepository.observeTopics(subject.id).first()
        if (topics.isEmpty()) return subject.copy(progressPercent = 0)
        val computed = topicsProgress(topics)
        val avg = computed.sumOf { it.progressPercent } / computed.size
        return subject.copy(progressPercent = avg)
    }

    suspend fun subjectsProgress(subjects: List<Subject>): List<Subject> = subjects.map { subjectProgress(it) }

    /** Текущая серия дней подряд с хотя бы одним отвеченным заданием (считая сегодня). */
    suspend fun currentStreakDays(): Int {
        val dates = userAnswerDao.distinctAnsweredDates().toHashSet()
        if (dates.isEmpty()) return 0
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        var streak = 0
        while (dates.contains(fmt.format(cal.time))) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    /**
     * Пересчитывает прогресс достижений (метаданные из Room, прогресс/
     * разблокировка из реальных данных) и попутно рассылает уведомления
     * за только что разблокированные. Безопасно вызывать много раз откуда
     * угодно (после теста, при открытии экранов) повторно не уведомит.
     */
    suspend fun computeAchievements(
        mathSubjectId: String = "math",
        mathSubjectName: String = "Математика",
        rusSubjectName: String = "Русский язык",
        physSubjectName: String = "Физика"
    ): List<Achievement> {
        val storedAchievements = achievementDao.observeAll().first().map {
            Achievement(it.id, it.title, it.description, it.progressCurrent, it.progressTarget, it.isUnlocked)
        }

        val solvedTotal = userAnswerDao.totalCount()
        val completedTests = examVariantDao.completedCount()
        val streak = currentStreakDays()
        val overallAccuracy = progressRepository.getAccuracyPercent()
        val subjectAccuracy = progressRepository.getSubjectAccuracyMap()

        val mathTopics = subjectRepository.observeTopics(mathSubjectId).first()
        val mathTopicsProgress = topicsProgress(mathTopics)
        val mathTopicsCompleted = mathTopicsProgress.count { it.progressPercent >= 100 }
        val mathTopicsTotal = mathTopics.size.coerceAtLeast(1)

        val previouslyUnlockedIds = unlockedAchievementDao.getAllIds().toHashSet()

        val computed = storedAchievements.map { a ->
            val (current, target) = when (a.id) {
                "streak_3", "streak_7", "streak_14" -> streak to a.progressTarget
                "solved_1", "solved_100" -> solvedTotal to a.progressTarget
                "tests_10", "tests_50" -> completedTests to a.progressTarget
                "math_genius" -> (subjectAccuracy[mathSubjectName] ?: 0) to a.progressTarget
                "rus_master" -> (subjectAccuracy[rusSubjectName] ?: 0) to a.progressTarget
                "phys_expert" -> (subjectAccuracy[physSubjectName] ?: 0) to a.progressTarget
                "accuracy_90" -> overallAccuracy to a.progressTarget
                "oge_master" -> mathTopicsCompleted to mathTopicsTotal
                else -> a.progressCurrent to a.progressTarget
            }
            val meetsTarget = current >= target
            val alreadyUnlocked = previouslyUnlockedIds.contains(a.id)
            a.copy(
                progressCurrent = current.coerceAtMost(target),
                progressTarget = target,
                isUnlocked = alreadyUnlocked || meetsTarget
            )
        }

        // Новые разблокировки: запоминаем и уведомляем.
        computed.filter { it.isUnlocked && it.id !in previouslyUnlockedIds }.forEach { newly ->
            unlockedAchievementDao.insert(UnlockedAchievementEntity(newly.id, System.currentTimeMillis()))
            NotificationHelper.showAchievementNotification(appContext, newly.title, newly.description)
        }

        return computed
    }
}
