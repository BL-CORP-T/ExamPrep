package ru.examprep.examprep

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import ru.examprep.examprep.notifications.NotificationHelper
import ru.examprep.examprep.ui.navigation.AppNavGraph
import ru.examprep.examprep.ui.theme.OgeEgePrepTheme

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    // Экран, на который нужно перейти сразу после запуска, например, тап по
    // уведомлению "Доступно обновление" открывает Настройки напрямую.
    private var pendingOpenScreen by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as OgeEgePrepApp
        pendingOpenScreen = intent?.getStringExtra(NotificationHelper.EXTRA_OPEN_SCREEN)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            val darkTheme by app.container.settingsDataStore.darkThemeEnabled.collectAsState(initial = false)
            OgeEgePrepTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavGraph(
                        app = app,
                        pendingOpenScreen = pendingOpenScreen,
                        onPendingOpenScreenConsumed = { pendingOpenScreen = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingOpenScreen = intent.getStringExtra(NotificationHelper.EXTRA_OPEN_SCREEN)
    }
}
