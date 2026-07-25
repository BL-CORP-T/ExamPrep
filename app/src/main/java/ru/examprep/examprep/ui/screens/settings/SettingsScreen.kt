package ru.examprep.examprep.ui.screens.settings

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ru.examprep.examprep.BuildConfig
import ru.examprep.examprep.domain.model.ExamType
import ru.examprep.examprep.ui.theme.OrangeGradient
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    bankSyncViewModel: BankSyncViewModel,
    appUpdateViewModel: AppUpdateViewModel,
    onBack: () -> Unit,
    onOpenDebug: () -> Unit = {},
    onOpenSupport: () -> Unit = {},
    onInstallApk: (Context, java.io.File) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val userName by viewModel.userName.collectAsState(initial = "Пользователь")
    val notifications by viewModel.notifications.collectAsState(initial = true)
    val dailyReminder by viewModel.dailyReminder.collectAsState(initial = true)
    val soundEffects by viewModel.soundEffects.collectAsState(initial = true)
    val darkTheme by viewModel.darkTheme.collectAsState(initial = false)
    val examType by viewModel.examType.collectAsState(initial = ExamType.OGE)
    val syncState by bankSyncViewModel.state.collectAsState()
    val updateState by appUpdateViewModel.state.collectAsState()
    val isResetting by viewModel.isResetting.collectAsState()
    val resetDone by viewModel.resetDone.collectAsState()
    val reminderHour by viewModel.reminderHour.collectAsState(initial = 15)
    val reminderMinute by viewModel.reminderMinute.collectAsState(initial = 0)
    var showTimePicker by remember { mutableStateOf(false) }

    var showResetConfirm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(syncState.lastResultMessage, syncState.errorMessage) {
        val message = syncState.lastResultMessage ?: syncState.errorMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            bankSyncViewModel.dismissMessage()
        }
    }
    LaunchedEffect(updateState.infoMessage, updateState.errorMessage) {
        val message = updateState.infoMessage ?: updateState.errorMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            appUpdateViewModel.dismissMessage()
        }
    }
    LaunchedEffect(resetDone) {
        if (resetDone) {
            snackbarHostState.showSnackbar("Прогресс сброшен")
            viewModel.consumeResetDone()
        }
    }

    // Диалог подтверждения загрузки банка заданий, данные уже скачаны в память,
    // но НЕ записаны в Room, пока пользователь явно не нажмёт "Подтвердить".
    if (syncState.pendingQuestionsCount != null && syncState.pendingQuestionsCount!! > 0) {
        AlertDialog(
            onDismissRequest = { bankSyncViewModel.dismissPendingUpdate() },
            title = { Text("Найдено обновление банка") },
            text = {
                Text(
                    "Доступна версия банка №${syncState.pendingRemoteVersion} — " +
                        "${syncState.pendingQuestionsCount} заданий. Загрузить их в приложение?"
                )
            },
            confirmButton = {
                TextButton(onClick = { bankSyncViewModel.confirmApply() }) { Text("Подтвердить") }
            },
            dismissButton = {
                TextButton(onClick = { bankSyncViewModel.dismissPendingUpdate() }) { Text("Отмена") }
            }
        )
    }

    val availableUpdate = updateState.availableUpdate
    if (availableUpdate != null) {
        AlertDialog(
            onDismissRequest = { appUpdateViewModel.dismissUpdate() },
            title = { Text("Доступно обновление приложения") },
            text = {
                Column {
                    Text("Новая версия: ${availableUpdate.versionName}")
                    if (!availableUpdate.releaseNotes.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(availableUpdate.releaseNotes)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { appUpdateViewModel.downloadUpdate { file -> onInstallApk(context, file) } },
                    enabled = !updateState.isDownloading
                ) {
                    Text(if (updateState.isDownloading) "Загрузка..." else "Скачать и установить")
                }
            },
            dismissButton = {
                TextButton(onClick = { appUpdateViewModel.dismissUpdate() }) { Text("Позже") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Сбросить прогресс?") },
            text = { Text("Будут удалены вся история ответов, пройденные тесты, статистика и достижения. Отменить это действие нельзя.") },
            confirmButton = {
                TextButton(onClick = { viewModel.resetProgress(); showResetConfirm = false }) {
                    Text("Сбросить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Отмена") }
            }
        )
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = reminderHour,
            initialMinute = reminderMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Время напоминания") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setReminderTime(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Отмена") }
            }
        )
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
                Spacer(Modifier.width(8.dp))
                Text("Настройки", style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(Modifier.height(20.dp))

            Text("Имя пользователя", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            var nameField by remember(userName) { mutableStateOf(userName) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = nameField,
                    onValueChange = { nameField = it },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = { viewModel.setUserName(nameField) }) {
                    Icon(Icons.Filled.Check, contentDescription = "Сохранить")
                }
            }
            Spacer(Modifier.height(20.dp))

            SettingSwitchRow("Уведомления", "Получать уведомления", notifications, viewModel::setNotifications)
            SettingSwitchRow("Ежедневное напоминание", "Напоминать о занятиях", dailyReminder, viewModel::setDailyReminder)
            if (dailyReminder) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 4.dp, bottom = 4.dp)
                        .clickable { showTimePicker = true },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Время напоминания", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "%02d:%02d".format(reminderHour, reminderMinute),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            SettingSwitchRow("Звуковые эффекты", "Воспроизводить звуки", soundEffects, viewModel::setSoundEffects)
            SettingSwitchRow("Тёмная тема", "Изменить тему приложения", darkTheme, viewModel::setDarkTheme)

            Spacer(Modifier.height(20.dp))
            Text("Тип экзамена", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            ExamTypeOption("ОГЭ (9 класс)", examType == ExamType.OGE) { viewModel.setExamType(ExamType.OGE) }
            Spacer(Modifier.height(8.dp))
            ExamTypeOption("ЕГЭ (11 класс)", examType == ExamType.EGE) { viewModel.setExamType(ExamType.EGE) }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            Text("Банк заданий", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(4.dp))
            val lastSyncText = syncState.lastSyncMillis?.let {
                "Последнее обновление: " + SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("ru")).format(Date(it))
            } ?: "Ещё не обновлялось с сервера"
            Text(lastSyncText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { bankSyncViewModel.checkForUpdates() },
                enabled = !syncState.isChecking && !syncState.isApplying,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (syncState.isChecking || syncState.isApplying) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(if (syncState.isApplying) "Загрузка..." else "Проверка...")
                } else {
                    Text("Проверить обновления банка заданий")
                }
            }
            Text(
                "Новые задания появятся только после вашего подтверждения — ничего не скачивается автоматически.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            Text("Обновление приложения", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(4.dp))
            // Версия видна всегда, из BuildConfig — не нужно ходить в сеть, чтобы её узнать.
            Text(
                "Установлена версия: ${BuildConfig.VERSION_NAME} (сборка ${BuildConfig.VERSION_CODE})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { appUpdateViewModel.checkForUpdate() },
                enabled = !updateState.isChecking,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (updateState.isChecking) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Проверка...")
                } else {
                    Text("Проверить обновление приложения")
                }
            }
            Text(
                "Приложение не из Google Play — при обновлении система попросит разрешить установку из этого источника.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            Text("Сброс данных", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showResetConfirm = true },
                enabled = !isResetting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isResetting) "Сброс..." else "Сбросить весь прогресс", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            Text("Помощь", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenSupport, modifier = Modifier.fillMaxWidth()) {
                Text("Написать в поддержку")
            }

            if (BuildConfig.DEBUG) {
                Spacer(Modifier.height(24.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = onOpenDebug) {
                    Text("Отладка (тест уведомлений)")
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ExamTypeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) OrangeGradient else androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(label, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
    }
}
