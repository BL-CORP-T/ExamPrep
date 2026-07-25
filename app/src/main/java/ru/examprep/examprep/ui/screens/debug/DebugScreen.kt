package ru.examprep.examprep.ui.screens.debug

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import ru.examprep.examprep.notifications.NotificationHelper
import ru.examprep.examprep.work.DailyReminderWorker
import ru.examprep.examprep.work.SyncWorker
import ru.examprep.examprep.work.UpdateCheckWorker

/**
 * Экран только для разработки/тестирования, вызывает push-уведомления
 * и фоновые задачи немедленно, не дожидаясь их реального расписания
 * (ежедневное напоминание раз в сутки, синхронизация банка тоже раз в сутки).
 * Доступен из Настроек -> "Отладка (тест уведомлений)".
 */
@Composable
fun DebugScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var lastAction by remember { mutableStateOf<String?>(null) }

    val permissionStatus = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (granted) "Разрешено" else "Не разрешено, включите в системных настройках приложения"
        } else {
            "Не требуется (Android < 13)"
        }
    }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Spacer(Modifier.width(8.dp))
            Text("Отладка", style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Раздел для разработчика: проверка push-уведомлений и фоновых задач без ожидания реального расписания.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))

        InfoRow("Разрешение на уведомления", permissionStatus)
        Spacer(Modifier.height(20.dp))

        DebugButton("Показать тестовое уведомление сейчас") {
            NotificationHelper.showReminderNotification(context)
            lastAction = "Уведомление отправлено напрямую (NotificationHelper)"
        }
        Spacer(Modifier.height(10.dp))
        DebugButton("Запустить DailyReminderWorker сейчас") {
            DailyReminderWorker.triggerNow(context)
            lastAction = "DailyReminderWorker поставлен в очередь WorkManager, уведомление появится через несколько секунд, если включено в Настройках"
        }
        Spacer(Modifier.height(10.dp))
        DebugButton("Запустить синхронизацию банка заданий сейчас") {
            SyncWorker.syncNow(context)
            lastAction = "SyncWorker поставлен в очередь WorkManager"
        }
        Spacer(Modifier.height(10.dp))
        DebugButton("Проверить обновления (банк + приложение) сейчас") {
            UpdateCheckWorker.checkNow(context)
            lastAction = "UpdateCheckWorker поставлен в очередь, если найдёт обновления, придёт уведомление через несколько секунд"
        }

        if (lastAction != null) {
            Spacer(Modifier.height(20.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                Text(lastAction!!, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            "Проверить фоновые задачи WorkManager детально можно через adb:\n" +
                "adb shell dumpsys jobscheduler | grep -A 20 ru.examprep.examprep",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun DebugButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().height(52.dp)) {
        Text(text)
    }
}
