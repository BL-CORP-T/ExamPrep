package ru.examprep.examprep.ui.screens.support

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.examprep.examprep.BuildConfig
import ru.examprep.examprep.di.AppConfig
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack

private val TOPICS = listOf("Ошибка в приложении", "Ошибка в задании", "Предложение", "Другое")

@Composable
fun SupportScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var topic by remember { mutableStateOf(TOPICS.first()) }
    var topicMenuExpanded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
                Spacer(Modifier.width(8.dp))
                Text("Поддержка", style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Опишите проблему или предложение — откроется ваше почтовое приложение с уже заполненным письмом, останется только нажать «Отправить».",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))

            Text("Тема обращения", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            Box {
                OutlinedButton(onClick = { topicMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(topic, modifier = Modifier.weight(1f))
                }
                DropdownMenu(expanded = topicMenuExpanded, onDismissRequest = { topicMenuExpanded = false }) {
                    TOPICS.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = { topic = option; topicMenuExpanded = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            Text("Сообщение", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(min = 160.dp),
                placeholder = { Text("Опишите подробно, что случилось или что предлагаете улучшить") }
            )

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (message.isBlank()) {
                        scope.launch { snackbarHostState.showSnackbar("Опишите проблему или предложение перед отправкой") }
                        return@Button
                    }
                    val sent = tryOpenEmailClient(context, topic, message)
                    if (!sent) {
                        // Почтового клиента нет, то не оставляем человека ни с чем: копируем текст письма в буфер, чтобы отправить любым
                        // другим способом (мессенджер, веб-почта и т.п.).
                        copySupportTextToClipboard(clipboardManager, topic, message)
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Почтовое приложение не найдено. Текст письма скопирован — вставьте его в любое приложение для связи."
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Отправить в поддержку")
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Получатель: ${AppConfig.SUPPORT_EMAIL}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun buildEmailBody(message: String): String {
    val diagnostics = "\n\n---\nВерсия приложения: ${BuildConfig.VERSION_NAME} (сборка ${BuildConfig.VERSION_CODE})\n" +
            "Устройство: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE}"
    return message + diagnostics
}

private fun buildEmailSubject(topic: String) = "ОГЭ • ЕГЭ Подготовка — $topic"

/**
 * Пытается открыть почтовый клиент. Не полагается только на resolveActivity()
 * Поэтому дополнительно ловит ActivityNotFoundException.
 */
private fun tryOpenEmailClient(context: Context, topic: String, message: String): Boolean {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(AppConfig.SUPPORT_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, buildEmailSubject(topic))
        putExtra(Intent.EXTRA_TEXT, buildEmailBody(message))
    }
    return try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}

private fun copySupportTextToClipboard(clipboardManager: ClipboardManager, topic: String, message: String) {
    val fullText = "Кому: ${AppConfig.SUPPORT_EMAIL}\n" +
            "Тема: ${buildEmailSubject(topic)}\n\n" +
            buildEmailBody(message)
    clipboardManager.setText(AnnotatedString(fullText))
}
