package ru.examprep.examprep.work

import android.content.Context
import androidx.work.*
import ru.examprep.examprep.data.local.AppDatabase
import ru.examprep.examprep.data.local.SettingsDataStore
import ru.examprep.examprep.data.repository.BankSyncRepository
import ru.examprep.examprep.di.NetworkModule

/**
 * ТОЛЬКО для экрана "Отладка", скачивает и
 * СРАЗУ применяет банк заданий, минуя диалог подтверждения пользователя.
 * Обычный пользовательский путь синхронизации, через Настройки
 * (BankSyncViewModel), где применение возможно только после явного
 * подтверждения в диалоге. Здесь подтверждение не нужно, т.к. кнопка живёт
 * в разработческом разделе и вызывается разработчиком, а не конечным пользователем.
 */
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getInstance(applicationContext)
        val settings = SettingsDataStore(applicationContext)
        val bankSyncRepository = BankSyncRepository(NetworkModule.bankApi, db, settings)

        return runCatching {
            bankSyncRepository.checkForUpdates(NetworkModule.DEFAULT_BANK_URL)
            bankSyncRepository.applyPending()
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() } // нет сети/ошибка -> попробуем позже
        )
    }

    companion object {
        /** Только для экрана "Отладка": запустить синхронизацию немедленно, без подтверждения. */
        fun syncNow(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
