package ru.examprep.examprep.data.local.dao

import androidx.room.*
import ru.examprep.examprep.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects WHERE examType = :examType")
    fun observeSubjects(examType: String): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(subjects: List<SubjectEntity>)

    @Query("UPDATE subjects SET progressPercent = :percent WHERE id = :subjectId")
    suspend fun updateProgress(subjectId: String, percent: Int)

    @Query("DELETE FROM subjects")
    suspend fun deleteAll()
}

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics WHERE subjectId = :subjectId ORDER BY taskNumberInExam")
    fun observeTopics(subjectId: String): Flow<List<TopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(topics: List<TopicEntity>)

    @Query("DELETE FROM topics")
    suspend fun deleteAll()
}

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions WHERE topicId = :topicId")
    suspend fun getByTopic(topicId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE examType = :examType ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandom(examType: String, limit: Int): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE topicId = :topicId ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomByTopic(topicId: String, limit: Int): List<QuestionEntity>

    @Query(
        """
        SELECT q.* FROM questions q
        INNER JOIN topics t ON t.id = q.topicId
        WHERE t.subjectId = :subjectId
        ORDER BY RANDOM() LIMIT :limit
        """
    )
    suspend fun getRandomBySubject(subjectId: String, limit: Int): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<String>): List<QuestionEntity>

    @Query("SELECT MAX(updatedAtMillis) FROM questions")
    suspend fun getLastUpdateTimestamp(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(questions: List<QuestionEntity>)

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun count(): Int

    @Query("DELETE FROM questions")
    suspend fun deleteAll()
}

@Dao
interface ExamVariantDao {
    @Query("SELECT * FROM exam_variants ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<ExamVariantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(variant: ExamVariantEntity)

    @Query("SELECT * FROM exam_variants WHERE id = :id")
    suspend fun getById(id: String): ExamVariantEntity?

    @Query("SELECT COUNT(*) FROM exam_variants WHERE isCompleted = 1")
    suspend fun completedCount(): Int

    @Query("DELETE FROM exam_variants")
    suspend fun deleteAll()
}

@Dao
interface UserAnswerDao {
    @Insert
    suspend fun insert(answer: UserAnswerEntity)

    @Query("SELECT COUNT(*) FROM user_answers WHERE isCorrect = 1")
    suspend fun correctCount(): Int

    @Query("SELECT COUNT(*) FROM user_answers")
    suspend fun totalCount(): Int

    @Query("SELECT * FROM user_answers ORDER BY answeredAtMillis DESC")
    fun observeAll(): Flow<List<UserAnswerEntity>>

    @Query("SELECT * FROM user_answers WHERE questionId IN (:questionIds) ORDER BY answeredAtMillis DESC")
    suspend fun getAnswersForQuestions(questionIds: List<String>): List<UserAnswerEntity>

    @Query("SELECT DISTINCT date(answeredAtMillis / 1000, 'unixepoch') FROM user_answers ORDER BY 1 DESC")
    suspend fun distinctAnsweredDates(): List<String>

    @Query("DELETE FROM user_answers")
    suspend fun deleteAll()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(achievements: List<AchievementEntity>)
}

@Dao
interface StudySessionDao {
    @Insert
    suspend fun insert(session: StudySessionEntity)

    @Query("SELECT COALESCE(SUM(endMillis - startMillis), 0) FROM study_sessions")
    suspend fun totalDurationMillis(): Long

    @Query("DELETE FROM study_sessions")
    suspend fun deleteAll()
}

data class SubjectAccuracyRow(val subjectName: String, val percent: Int)
data class DayCountRow(val dow: Int, val cnt: Int)

@Dao
interface UnlockedAchievementDao {
    @Query("SELECT achievementId FROM unlocked_achievements")
    suspend fun getAllIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: UnlockedAchievementEntity)

    @Query("DELETE FROM unlocked_achievements")
    suspend fun deleteAll()
}

@Dao
interface TheoryDao {
    @Query("SELECT * FROM theory WHERE topicId = :topicId")
    fun observeByTopic(topicId: String): Flow<TheoryEntity?>

    @Query("SELECT topicId FROM theory WHERE subjectId = :subjectId")
    suspend fun getAvailableTopicIds(subjectId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<TheoryEntity>)

    @Query("SELECT COUNT(*) FROM theory")
    suspend fun count(): Int

    @Query("DELETE FROM theory")
    suspend fun deleteAll()
}

@Dao
interface QuestionNoteDao {
    @Query("SELECT * FROM question_notes WHERE questionId = :questionId")
    suspend fun getByQuestion(questionId: String): QuestionNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: QuestionNoteEntity)

    @Query("DELETE FROM question_notes")
    suspend fun deleteAll()
}

@Dao
interface StatsDao {
    @Query(
        """
        SELECT s.name as subjectName,
               CAST(ROUND(SUM(CASE WHEN ua.isCorrect THEN 1 ELSE 0 END) * 100.0 / COUNT(*)) AS INTEGER) as percent
        FROM user_answers ua
        JOIN questions q ON q.id = ua.questionId
        JOIN topics t ON t.id = q.topicId
        JOIN subjects s ON s.id = t.subjectId
        GROUP BY s.name
        """
    )
    suspend fun subjectAccuracy(): List<SubjectAccuracyRow>

    @Query(
        """
        SELECT CAST(strftime('%w', answeredAtMillis / 1000, 'unixepoch') AS INTEGER) as dow,
               COUNT(*) as cnt
        FROM user_answers
        GROUP BY dow
        """
    )
    suspend fun weeklyActivity(): List<DayCountRow>
}
