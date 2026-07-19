package ru.examprep.examprep.work

import android.content.Context
import androidx.work.*
import ru.examprep.examprep.data.local.SettingsDataStore
import ru.examprep.examprep.notifications.NotificationHelper
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Ежедневное напоминание позаниматься. Показывает уведомление, только если
 * пользователь не отключил его в Настройках ("Ежедневное напоминание").
 */
class DailyReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val settings = SettingsDataStore(applicationContext)
        val enabled = settings.dailyReminderEnabled.first()
        val notificationsAllowed = settings.notificationsEnabled.first()

        if (enabled && notificationsAllowed) {
            NotificationHelper.showReminderNotification(applicationContext)
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "daily_reminder"

        fun schedulePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(1, TimeUnit.HOURS) // первое напоминание — примерно через час после установки
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        /** Для отладочного экрана: показать напоминание прямо сейчас, не дожидаясь расписания. */
        fun triggerNow(context: Context) {
            val request = OneTimeWorkRequestBuilder<DailyReminderWorker>().build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
