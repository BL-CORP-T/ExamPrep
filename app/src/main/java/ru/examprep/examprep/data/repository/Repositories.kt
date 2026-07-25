package ru.examprep.examprep.data.repository

import ru.examprep.examprep.data.local.dao.*
import ru.examprep.examprep.data.local.entity.*
import ru.examprep.examprep.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Общий принцип сначала офлайн: экраны всегда читают данные из Room (Flow).
 * Обновление банка заданий из сети происходит ТОЛЬКО через BankSyncRepository,
 * с согласия пользователя (кнопка в Настройках) эти репозитории сами по
 * себе с сетью больше не работают, только с локальной базой.
 */
class SubjectRepository(
    private val subjectDao: SubjectDao,
    private val topicDao: TopicDao
) {
    fun observeSubjects(examType: ExamType): Flow<List<Subject>> =
        subjectDao.observeSubjects(examType.name).map { list ->
            list.map { it.toDomain() }
        }

    fun observeTopics(subjectId: String): Flow<List<Topic>> =
        topicDao.observeTopics(subjectId).map { list -> list.map { it.toDomain() } }
}

class QuestionRepository(
    private val questionDao: QuestionDao
) {
    suspend fun getQuestionsForTopic(topicId: String): List<Question> =
        questionDao.getByTopic(topicId).map { it.toDomain() }

    /** Генерация варианта = случайная выборка из локального банка заданий по теме экзамена. */
    suspend fun generateVariant(examType: ExamType, size: Int): List<Question> =
        questionDao.getRandom(examType.name, size).map { it.toDomain() }

    /** Точечная тренировка по конкретной теме (кнопка "Тематика"). */
    suspend fun generateVariantForTopic(topicId: String, size: Int): List<Question> =
        questionDao.getRandomByTopic(topicId, size).map { it.toDomain() }

    /** Генерация варианта только по одному предмету (произвольная случайная выборка для быстрого теста). */
    suspend fun generateVariantForSubject(subjectId: String, size: Int): List<Question> =
        questionDao.getRandomBySubject(subjectId, size).map { it.toDomain() }

    /**
     * Сгенерированный вариант: ровно одно задание на каждую тему
     * предмета, в порядке возрастания номера задания в экзамене (taskNumberInExam).
     * Так структура сгенерированного варианта повторяет ОГЭ/ЕГЭ
     */
    suspend fun generateRealVariant(topicsOrderedByNumber: List<Topic>): List<Question> =
        topicsOrderedByNumber.mapNotNull { topic ->
            questionDao.getRandomByTopic(topic.id, 1).firstOrNull()?.toDomain()
        }

    suspend fun getByIds(ids: List<String>): List<Question> =
        questionDao.getByIds(ids).map { it.toDomain() }

    suspend fun hasLocalBank(): Boolean = questionDao.count() > 0
}

class TheoryRepository(
    private val theoryDao: TheoryDao
) {
    fun observeTheory(topicId: String): Flow<Theory?> =
        theoryDao.observeByTopic(topicId).map { it?.toDomain() }

    suspend fun getAvailableTopicIds(subjectId: String): Set<String> =
        theoryDao.getAvailableTopicIds(subjectId).toSet()

    suspend fun hasAnyTheory(): Boolean = theoryDao.count() > 0
}

class NotesRepository(
    private val noteDao: QuestionNoteDao
) {
    suspend fun getNote(questionId: String): String =
        noteDao.getByQuestion(questionId)?.text ?: ""

    suspend fun saveNote(questionId: String, text: String) {
        noteDao.upsert(QuestionNoteEntity(questionId, text, System.currentTimeMillis()))
    }
}

class ExamVariantRepository(
    private val variantDao: ExamVariantDao
) {
    fun observeVariants(): Flow<List<ExamVariant>> =
        variantDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: String): ExamVariant? = variantDao.getById(id)?.toDomain()

    suspend fun save(variant: ExamVariant) {
        variantDao.upsert(
            ExamVariantEntity(
                id = variant.id,
                examType = variant.examType.name,
                createdAtMillis = variant.createdAtMillis,
                questionIds = variant.questionIds,
                isCompleted = variant.isCompleted,
                scorePercent = variant.scorePercent
            )
        )
    }

    suspend fun markCompleted(id: String, scorePercent: Int) {
        val current = variantDao.getById(id) ?: return
        variantDao.upsert(current.copy(isCompleted = true, scorePercent = scorePercent))
    }
}

class ProgressRepository(
    private val userAnswerDao: UserAnswerDao,
    private val achievementDao: AchievementDao,
    private val studySessionDao: StudySessionDao,
    private val statsDao: StatsDao,
    private val examVariantDao: ExamVariantDao,
    private val unlockedAchievementDao: UnlockedAchievementDao,
    private val questionNoteDao: QuestionNoteDao
) {
    suspend fun recordAnswer(questionId: String, given: String, correct: Boolean) {
        userAnswerDao.insert(
            UserAnswerEntity(
                questionId = questionId,
                givenAnswer = given,
                isCorrect = correct,
                answeredAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordStudySession(startMillis: Long, endMillis: Long) {
        if (endMillis <= startMillis) return
        studySessionDao.insert(StudySessionEntity(startMillis = startMillis, endMillis = endMillis))
    }

    /** Полностью стирает историю ответов, тестов, учебных сессий и разблокированных достижений. */
    suspend fun resetAllProgress() {
        userAnswerDao.deleteAll()
        examVariantDao.deleteAll()
        studySessionDao.deleteAll()
        unlockedAchievementDao.deleteAll()
        questionNoteDao.deleteAll()
    }

    fun observeAchievements(): Flow<List<Achievement>> =
        achievementDao.observeAll().map { list ->
            list.map {
                Achievement(it.id, it.title, it.description, it.progressCurrent, it.progressTarget, it.isUnlocked)
            }
        }

    suspend fun getAccuracyPercent(): Int {
        val total = userAnswerDao.totalCount()
        if (total == 0) return 0
        val correct = userAnswerDao.correctCount()
        return (correct * 100) / total
    }

    /** Точность по каждому предмету (имя предмета -> процент верных ответов). */
    suspend fun getSubjectAccuracyMap(): Map<String, Int> =
        statsDao.subjectAccuracy().associate { it.subjectName to it.percent }

    /** Последний данный ответ на каждое из указанных заданий (для экрана результатов теста). */
    suspend fun getLatestAnswers(questionIds: List<String>): Map<String, UserAnswerEntity> =
        userAnswerDao.getAnswersForQuestions(questionIds)
            .groupBy { it.questionId }
            .mapValues { (_, answers) -> answers.first() }

    /** Полная статистика для экрана "Прогресс обучения". */
    suspend fun getStatistics(): StudyStatistics {
        val solvedTotal = userAnswerDao.totalCount()
        val averagePercent = getAccuracyPercent()
        val studyMinutes = (studySessionDao.totalDurationMillis() / 60000).toInt()

        val bySubject = statsDao.subjectAccuracy().associate { it.subjectName to it.percent }

        val dowRows = statsDao.weeklyActivity().associate { it.dow to it.cnt }
        val labels = listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")
        val sqliteDow = listOf(1, 2, 3, 4, 5, 6, 0)
        val weekly = labels.indices.associate { i -> labels[i] to (dowRows[sqliteDow[i]] ?: 0) }

        return StudyStatistics(
            solvedTasksTotal = solvedTotal,
            studyTimeMinutes = studyMinutes,
            averageScorePercent = averagePercent,
            subjectAccuracy = bySubject,
            weeklyActivity = weekly
        )
    }
}

data class StudyStatistics(
    val solvedTasksTotal: Int,
    val studyTimeMinutes: Int,
    val averageScorePercent: Int,
    val subjectAccuracy: Map<String, Int>,
    val weeklyActivity: Map<String, Int>
)

private fun SubjectEntity.toDomain() = Subject(id, name, ExamType.valueOf(examType), topicsCount, progressPercent)
private fun TopicEntity.toDomain() = Topic(id, subjectId, name, taskNumberInExam, progressPercent)
private fun TheoryEntity.toDomain() = Theory(topicId, subjectId, title, content)
private fun ExamVariantEntity.toDomain() = ExamVariant(id, ExamType.valueOf(examType), createdAtMillis, questionIds, isCompleted, scorePercent)
private fun QuestionEntity.toDomain() = Question(
    id = id,
    topicId = topicId,
    examType = ExamType.valueOf(examType),
    text = text,
    imageUrl = imageUrl,
    options = optionIds.indices.map { i ->
        AnswerOption(optionIds[i], optionTexts.getOrElse(i) { "" }, isCorrect = optionIds[i] == correctOptionId)
    },
    correctShortAnswer = correctShortAnswer,
    explanation = explanation,
    difficulty = difficulty
)
