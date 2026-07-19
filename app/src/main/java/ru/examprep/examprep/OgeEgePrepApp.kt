package ru.examprep.examprep

import android.app.Application
import ru.examprep.examprep.data.local.AppDatabase
import ru.examprep.examprep.data.local.SeedData
import ru.examprep.examprep.di.AppContainer
import ru.examprep.examprep.notifications.NotificationHelper
import ru.examprep.examprep.work.DailyReminderWorker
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
        // Автоматическая фоновая синхронизация НЕ запускается: банк заданий
        // обновляется только по явному действию пользователя, кнопка
        // "Проверить обновления" в Настройках + подтверждение в диалоге
        // (см. BankSyncViewModel). SyncWorker.syncNow(context) остаётся
        // доступен из экрана "Отладка" для разработческого тестирования.
        DailyReminderWorker.schedulePeriodic(this) // ежедневное напоминание позаниматься

        CoroutineScope(Dispatchers.IO).launch {
            // Версионный пересидинг: при каждом обновлении демо-банка (SeedData.CURRENT_VERSION)
            // старые локальные данные удаляются и заливаются заново — не нужно вручную
            // очищать данные приложения после каждого обновления контента.
            val db = AppDatabase.getInstance(applicationContext)
            val storedVersion = container.settingsDataStore.seedVersion.first()
            if (storedVersion < SeedData.CURRENT_VERSION) {
                SeedData.reseed(db)
                container.settingsDataStore.setSeedVersion(SeedData.CURRENT_VERSION)
            }
        }
    }
}
