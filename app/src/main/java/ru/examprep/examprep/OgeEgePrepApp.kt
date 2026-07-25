package ru.examprep.examprep

import android.app.Application
import ru.examprep.examprep.data.local.AppDatabase
import ru.examprep.examprep.data.local.SeedData
import ru.examprep.examprep.di.AppContainer
import ru.examprep.examprep.notifications.NotificationHelper
import ru.examprep.examprep.work.DailyReminderWorker
import ru.examprep.examprep.work.UpdateCheckWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class OgeEgePrepApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        NotificationHelper.createChannel(this)
        // Фоновая проверка обновлений (банк заданий + версия приложения)
        // запускается автоматически, раз в 6 часов, и работает даже когда
        // приложение закрыто, при находке уведомляет пользователя.
        // Но сам процесс обновления по-прежнему требует захода в
        // Настройки и явного подтверждения, воркер только проверяет и
        // уведомляет, никогда не пишет в базу сам (см. UpdateCheckWorker).
        UpdateCheckWorker.schedulePeriodic(this)

        CoroutineScope(Dispatchers.IO).launch {
            // Планируем ежедневное напоминание на основе сохраненных настроек пользователя
            val hour = container.settingsDataStore.reminderHour.first()
            val minute = container.settingsDataStore.reminderMinute.first()
            DailyReminderWorker.schedulePeriodic(this@OgeEgePrepApp, hour, minute)

            // Версионный пересидинг: при каждом обновлении демо-банка (SeedData.CURRENT_VERSION)
            // старые локальные данные удаляются и заливаются заново.
            val db = AppDatabase.getInstance(applicationContext)
            val storedVersion = container.settingsDataStore.seedVersion.first()
            if (storedVersion < SeedData.CURRENT_VERSION) {
                SeedData.reseed(db)
                container.settingsDataStore.setSeedVersion(SeedData.CURRENT_VERSION)
            }
        }
    }
}
