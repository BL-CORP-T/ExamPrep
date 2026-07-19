package ru.examprep.examprep.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val examType: String,
    val topicsCount: Int,
    val progressPercent: Int
)

@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val name: String,
    val taskNumberInExam: Int,
    val progressPercent: Int
)

@Entity(tableName = "questions")
@TypeConverters(StringListConverter::class)
data class QuestionEntity(
    @PrimaryKey val id: String,
    val topicId: String,
    val examType: String,
    val text: String,
    val imageUrl: String?,
    val optionIds: List<String>,   // храним id вариантов
    val optionTexts: List<String>, // тексты вариантов, тот же индекс
    val correctOptionId: String?,  // id правильного варианта (для заданий с выбором)
    val correctShortAnswer: String?, // правильный ответ (для заданий с кратким ответом)
    val explanation: String,
    val difficulty: Int,
    val updatedAtMillis: Long // для отслеживания актуальности при синхронизации
)

@Entity(tableName = "exam_variants")
@TypeConverters(StringListConverter::class)
data class ExamVariantEntity(
    @PrimaryKey val id: String,
    val examType: String,
    val createdAtMillis: Long,
    val questionIds: List<String>,
    val isCompleted: Boolean,
    val scorePercent: Int?
)

@Entity(tableName = "user_answers")
data class UserAnswerEntity(
    @PrimaryKey(autoGenerate = true) val autoId: Long = 0,
    val questionId: String,
    val givenAnswer: String,
    val isCorrect: Boolean,
    val answeredAtMillis: Long
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val progressCurrent: Int,
    val progressTarget: Int,
    val isUnlocked: Boolean
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startMillis: Long,
    val endMillis: Long
)

/**
 * Достижение, разблокированное хотя бы раз, остаётся разблокированным
 * навсегда (даже если стрик прервётся и т.п.) — и позволяет не слать
 * повторное уведомление о том же достижении при каждом пересчёте.
 */
@Entity(tableName = "unlocked_achievements")
data class UnlockedAchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAtMillis: Long
)

class StringListConverter {
    @TypeConverter
    fun fromList(value: List<String>): String = value.joinToString("|||")

    @TypeConverter
    fun toList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split("|||")
}
