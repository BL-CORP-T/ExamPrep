package ru.examprep.examprep.di

import android.content.Context
import ru.examprep.examprep.data.local.AppDatabase
import ru.examprep.examprep.data.local.SettingsDataStore
import ru.examprep.examprep.data.repository.*
import ru.examprep.examprep.update.AppUpdateManager

/**
 * Простой ручной DI-контейнер.
 */
class AppContainer(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val appContext = context.applicationContext

    val subjectRepository = SubjectRepository(db.subjectDao(), db.topicDao())
    val questionRepository = QuestionRepository(db.questionDao())
    val theoryRepository = TheoryRepository(db.theoryDao())
    val examVariantRepository = ExamVariantRepository(db.examVariantDao())
    val progressRepository = ProgressRepository(
        db.userAnswerDao(), db.achievementDao(), db.studySessionDao(), db.statsDao(),
        db.examVariantDao(), db.unlockedAchievementDao(), db.questionNoteDao()
    )
    val progressCalculator = ProgressCalculator(
        questionRepository, progressRepository, subjectRepository,
        db.examVariantDao(), db.userAnswerDao(), db.achievementDao(),
        db.unlockedAchievementDao(), appContext
    )
    val settingsDataStore = SettingsDataStore(context)
    val notesRepository = NotesRepository(db.questionNoteDao())

    // Банк заданий и обновление самого приложения, оба через простые статические JSON-файлы
    val bankSyncRepository = BankSyncRepository(NetworkModule.bankApi, db, settingsDataStore)
    val appUpdateManager = AppUpdateManager(appContext, NetworkModule.bankApi)
}
