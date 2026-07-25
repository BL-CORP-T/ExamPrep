package ru.examprep.examprep.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ru.examprep.examprep.MainActivity
import ru.examprep.examprep.R

object NotificationHelper {
    const val CHANNEL_REMINDER_ID = "daily_reminder"
    const val CHANNEL_ACHIEVEMENTS_ID = "achievements"
    const val CHANNEL_UPDATES_ID = "updates"
    const val EXTRA_OPEN_SCREEN = "open_screen"
    const val SCREEN_SETTINGS = "settings"

    private const val REMINDER_NOTIFICATION_ID = 1001
    private const val BANK_UPDATE_NOTIFICATION_ID = 1002
    private const val APP_UPDATE_NOTIFICATION_ID = 1003

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_REMINDER_ID,
                    "Напоминания об учёбе",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Ежедневные напоминания позаниматься перед ОГЭ/ЕГЭ" }
            )
            manager?.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ACHIEVEMENTS_ID,
                    "Достижения",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Уведомления о новых разблокированных достижениях" }
            )
            manager?.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_UPDATES_ID,
                    "Обновления",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Доступно обновление банка заданий или самого приложения" }
            )
        }
    }

    /**
     * Показывает напоминание. Требует разрешение.
     * Вызывающий код должен убедиться, что разрешение выдано, до вызова этого метода.
     */
    @android.annotation.SuppressLint("MissingPermission")
    fun showReminderNotification(
        context: Context,
        title: String = "Пора позаниматься! \uD83D\uDCDA",
        text: String = "10 минут практики сегодня — ближе к цели на ОГЭ/ЕГЭ"
    ) {
        showNotification(
            context = context,
            channelId = CHANNEL_REMINDER_ID,
            notificationId = REMINDER_NOTIFICATION_ID,
            title = title,
            text = text
        )
    }

    /** Уведомление о том, что пользователь только что разблокировал достижение. */
    @android.annotation.SuppressLint("MissingPermission")
    fun showAchievementNotification(context: Context, achievementTitle: String, achievementDescription: String) {
        showNotification(
            context = context,
            channelId = CHANNEL_ACHIEVEMENTS_ID,
            notificationId = achievementTitle.hashCode(),
            title = "Новое достижение: $achievementTitle \uD83C\uDFC6",
            text = achievementDescription
        )
    }

    /** Найдено обновление банка заданий (только уведомляет, а применение всё равно требует подтверждения в Настройках). */
    @android.annotation.SuppressLint("MissingPermission")
    fun showBankUpdateNotification(context: Context, questionsCount: Int, remoteVersion: Int) {
        showNotification(
            context = context,
            channelId = CHANNEL_UPDATES_ID,
            notificationId = BANK_UPDATE_NOTIFICATION_ID,
            title = "Доступно обновление банка заданий",
            text = "Версия $remoteVersion — $questionsCount заданий. Загрузите в Настройках.",
            openScreen = SCREEN_SETTINGS
        )
    }

    /** Найдено обновление самого приложения. */
    @android.annotation.SuppressLint("MissingPermission")
    fun showAppUpdateNotification(context: Context, versionName: String) {
        showNotification(
            context = context,
            channelId = CHANNEL_UPDATES_ID,
            notificationId = APP_UPDATE_NOTIFICATION_ID,
            title = "Доступно обновление приложения",
            text = "Версия $versionName готова к установке. Обновите в Настройках.",
            openScreen = SCREEN_SETTINGS
        )
    }

    @android.annotation.SuppressLint("MissingPermission")
    private fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        text: String,
        openScreen: String? = null
    ) {
        createChannel(context)
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (openScreen != null) putExtra(EXTRA_OPEN_SCREEN, openScreen)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_name)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
