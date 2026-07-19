package ru.examprep.examprep.data.repository

import ru.examprep.examprep.data.local.dao.ExamVariantDao
import ru.examprep.examprep.data.local.dao.UserAnswerDao
import ru.examprep.examprep.domain.model.Achievement
import ru.examprep.examprep.domain.model.Subject
import ru.examprep.examprep.domain.model.Topic
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Считает "живой" прогресс по темам/предметам и достижения на основе того,
 * что пользователь реально отвечал — вместо статичных чисел из демо-сидов.
 * Ничего не хранит в Room: прогресс всегда пересчитывается из user_answers.
 */
class ProgressCalculator(
    private val questionRepository: QuestionRepository,
    private val progressRepository: ProgressRepository,
    private val subjectRepository: SubjectRepository,
    private val examVariantDao: ExamVariantDao,
    private val userAnswerDao: UserAnswerDao
) {
    /** Прогресс по одной теме = доля заданий темы, отвеченных верно (по последней попытке). */
    suspend fun topicProgress(topic: Topic): Topic {
        val questions = questionRepository.getQuestionsForTopic(topic.id)
        if (questions.isEmpty()) return topic.copy(progressPercent = 0)
        val latest = progressRepository.getLatestAnswers(questions.map { it.id })
        val correct = latest.values.count { it.isCorrect }
        return topic.copy(progressPercent = (correct * 100) / questions.size)
    }

    suspend fun topicsProgress(topics: List<Topic>): List<Topic> = topics.map { topicProgress(it) }

    /** Прогресс предмета = среднее по прогрессу всех его тем. */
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
     * Пересчитывает прогресс сохранённых достижений (title/description берутся
     * из БД, а progressCurrent/progressTarget/isUnlocked — из реальных данных).
     * mathSubjectId/mathSubjectName привязаны к текущей демо-структуре
     * ("math" / "Математика") — при подключении настоящего бэкенда со своими
     * id предметов эти параметры нужно будет передавать динамически.
     */
    suspend fun computeAchievements(
        storedAchievements: List<Achievement>,
        mathSubjectId: String = "math",
        mathSubjectName: String = "Математика"
    ): List<Achievement> {
        val completedTests = examVariantDao.completedCount()
        val streak = currentStreakDays()
        val mathAccuracy = progressRepository.getSubjectAccuracyMap()[mathSubjectName] ?: 0

        val mathTopics = subjectRepository.observeTopics(mathSubjectId).first()
        val mathTopicsProgress = topicsProgress(mathTopics)
        val mathTopicsCompleted = mathTopicsProgress.count { it.progressPercent >= 100 }
        val mathTopicsTotal = mathTopics.size.coerceAtLeast(1)

        return storedAchievements.map { a ->
            when (a.id) {
                "streak_3", "streak_7" -> {
                    val current = streak.coerceAtMost(a.progressTarget)
                    a.copy(progressCurrent = current, isUnlocked = streak >= a.progressTarget)
                }
                "tests_50" -> {
                    val current = completedTests.coerceAtMost(a.progressTarget)
                    a.copy(progressCurrent = current, isUnlocked = completedTests >= a.progressTarget)
                }
                "math_genius" -> {
                    a.copy(progressCurrent = mathAccuracy, isUnlocked = mathAccuracy >= a.progressTarget)
                }
                "oge_master" -> {
                    a.copy(
                        progressCurrent = mathTopicsCompleted,
                        progressTarget = mathTopicsTotal,
                        isUnlocked = mathTopicsCompleted >= mathTopicsTotal
                    )
                }
                else -> a
            }
        }
    }
}
