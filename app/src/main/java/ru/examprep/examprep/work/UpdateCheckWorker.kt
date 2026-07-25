package ru.examprep.examprep.work

import android.content.Context
import androidx.work.*
import ru.examprep.examprep.data.local.AppDatabase
import ru.examprep.examprep.data.local.SettingsDataStore
import ru.examprep.examprep.data.repository.BankSyncRepository
import ru.examprep.examprep.di.NetworkModule
import ru.examprep.examprep.notifications.NotificationHelper
import ru.examprep.examprep.update.AppUpdateManager
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Фоновая проверка обновлений банка заданий и самого приложения.
 * Работает даже когда приложение закрыто.
 * ТОЛЬКО уведомляет, ничего не скачивает и не устанавливает автоматически:
 * применение обновления банка и APK всё равно требует захода в Настройки
 * и явного подтверждения.
 *
 * Интервал см. [schedulePeriodic].
 */
class UpdateCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val settings = SettingsDataStore(applicationContext)
        val notificationsAllowed = settings.notificationsEnabled.first()
        if (!notificationsAllowed) return Result.success() // пользователь сам отключил уведомления в Настройках

        val db = AppDatabase.getInstance(applicationContext)
        val bankSyncRepository = BankSyncRepository(NetworkModule.bankApi, db, settings)
        val appUpdateManager = AppUpdateManager(applicationContext, NetworkModule.bankApi)

        var anyFailure = false

        runCatching {
            val bankCheck = bankSyncRepository.checkForUpdates(NetworkModule.DEFAULT_BANK_URL)
            if (bankCheck.hasUpdate) {
                NotificationHelper.showBankUpdateNotification(
                    applicationContext, bankCheck.questionsCount, bankCheck.remoteVersion
                )
            }
        }.onFailure { anyFailure = true }

        runCatching {
            val appCheck = appUpdateManager.checkForUpdate(NetworkModule.DEFAULT_APP_VERSION_URL)
            if (appCheck.hasUpdate) {
                NotificationHelper.showAppUpdateNotification(applicationContext, appCheck.info.versionName)
            }
        }.onFailure { anyFailure = true }

        // Если оба запроса упали (например, нет интернета), просим WorkManager повторить позже.
        // Если сработал хотя бы один, считаем задачу выполненной, чтобы не копить лишние ретраи.
        return if (anyFailure) Result.retry() else Result.success()
    }

    companion object {
        private const val WORK_NAME = "update_check"

        /**
         * Интервал проверки обновлений в фоне. 6 часов, компромисс между
         * своевременностью (обновление будет замечено в тот же день) и
         * расходом батареи/трафика. Можно уменьшить вплоть до 15 минут
         * (жёсткий минимум Android для периодических задач), но для
         * контента, который обновляется редко, в этом нет практического смысла.
         */
        private val CHECK_INTERVAL = 6L to TimeUnit.HOURS

        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(CHECK_INTERVAL.first, CHECK_INTERVAL.second)
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.LINEAR, WorkRequest.MIN_BACKOFF_MILLIS, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        /** Для экрана "Отладка": проверить прямо сейчас, не дожидаясь расписания. */
        fun checkNow(context: Context) {
            val request = OneTimeWorkRequestBuilder<UpdateCheckWorker>().build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
