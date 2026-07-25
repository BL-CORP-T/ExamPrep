package ru.examprep.examprep.domain.model

/** Тип экзамена. */
enum class ExamType { OGE, EGE }

/** Предмет (Математика, Русский язык, Физика, ...). */
data class Subject(
    val id: String,
    val name: String,
    val examType: ExamType,
    val topicsCount: Int,
    val progressPercent: Int
)

/** Тема внутри предмета (например, "Теория вероятностей"). */
data class Topic(
    val id: String,
    val subjectId: String,
    val name: String,
    val taskNumberInExam: Int,
    val progressPercent: Int
)

/** Теоретическая статья по теме. */
data class Theory(
    val topicId: String,
    val subjectId: String,
    val title: String,
    val content: String
)

/** Одно задание. */
data class Question(
    val id: String,
    val topicId: String,
    val examType: ExamType,
    val text: String,
    val imageUrl: String? = null,
    val options: List<AnswerOption>,
    val correctShortAnswer: String? = null,
    val explanation: String,
    val difficulty: Int = 1
)

data class AnswerOption(
    val id: String,
    val text: String,
    val isCorrect: Boolean = false
)

/** Сгенерированный вариант экзамена (полный КИМ или мини-подборка). */
data class ExamVariant(
    val id: String,
    val examType: ExamType,
    val createdAtMillis: Long,
    val questionIds: List<String>,
    val isCompleted: Boolean = false,
    val scorePercent: Int? = null
)

/** Результат прохождения одного задания пользователем. */
data class UserAnswer(
    val questionId: String,
    val givenAnswer: String,
    val isCorrect: Boolean,
    val answeredAtMillis: Long
)

/** Достижение. */
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val progressCurrent: Int,
    val progressTarget: Int,
    val isUnlocked: Boolean
)

/** Общий прогресс пользователя. */
data class UserProgress(
    val overallPercent: Int,
    val subjectProgress: Map<String, Int>,
    val solvedTasksTotal: Int,
    val studyTimeMinutes: Int,
    val averageScorePercent: Int,
    val weeklyActivity: Map<String, Int>
)
