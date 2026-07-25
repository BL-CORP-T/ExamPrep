package ru.examprep.examprep.work

import android.content.Context
import androidx.work.*
import ru.examprep.examprep.data.local.SettingsDataStore
import ru.examprep.examprep.notifications.NotificationHelper
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Ежедневное напоминание позаниматься. Показывает уведомление, только если
 * пользователь не отключил его в Настройках ("Ежедневное напоминание").
 * Время показа настраивается пользователем, по умолчанию 15:00, хранится в SettingsDataStore.reminderHour/reminderMinute.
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

        /**
         * Планирует ежедневное напоминание на заданное время).
         * @param policy KEEP, не трогать уже запланированное (использовать при
         *   каждом запуске приложения); REPLACE, пересоздать с новым временем
         *   (использовать сразу после того, как пользователь поменял время в Настройках).
         */
        fun schedulePeriodic(
            context: Context,
            hour: Int,
            minute: Int,
            policy: ExistingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.KEEP
        ) {
            val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(millisUntil(hour, minute), TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, policy, request)
        }

        /** Сколько миллисекунд осталось до ближайшего часа:минуты (сегодня или завтра, если время уже прошло). */
        private fun millisUntil(hour: Int, minute: Int): Long {
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (target.timeInMillis <= now.timeInMillis) {
                target.add(Calendar.DAY_OF_YEAR, 1)
            }
            return target.timeInMillis - now.timeInMillis
        }

        /** Для отладочного экрана: показать напоминание прямо сейчас, не дожидаясь расписания. */
        fun triggerNow(context: Context) {
            val request = OneTimeWorkRequestBuilder<DailyReminderWorker>().build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}
