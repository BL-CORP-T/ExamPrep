package ru.examprep.examprep.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ru.examprep.examprep.data.local.dao.*
import ru.examprep.examprep.data.local.entity.*

@Database(
    entities = [
        SubjectEntity::class,
        TopicEntity::class,
        QuestionEntity::class,
        ExamVariantEntity::class,
        UserAnswerEntity::class,
        AchievementEntity::class,
        StudySessionEntity::class,
        UnlockedAchievementEntity::class,
        TheoryEntity::class,
        QuestionNoteEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun topicDao(): TopicDao
    abstract fun questionDao(): QuestionDao
    abstract fun examVariantDao(): ExamVariantDao
    abstract fun userAnswerDao(): UserAnswerDao
    abstract fun achievementDao(): AchievementDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun statsDao(): StatsDao
    abstract fun unlockedAchievementDao(): UnlockedAchievementDao
    abstract fun theoryDao(): TheoryDao
    abstract fun questionNoteDao(): QuestionNoteDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ogeege_prep.db"
                )
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
    }
}
