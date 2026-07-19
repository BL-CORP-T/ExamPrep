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

object NotificationHelper {
    const val CHANNEL_REMINDER_ID = "daily_reminder"
    const val CHANNEL_ACHIEVEMENTS_ID = "achievements"
    private const val REMINDER_NOTIFICATION_ID = 1001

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
        }
    }

    /**
     * Показывает напоминание. Требует разрешение POST_NOTIFICATIONS (Android 13+) —
     * вызывающий код должен убедиться, что разрешение выдано, до вызова этого метода.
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
            notificationId = achievementTitle.hashCode(), // стабильный id на достижение, чтобы не дублировать
            title = "Новое достижение: $achievementTitle \uD83C\uDFC6",
            text = achievementDescription
        )
    }

    @android.annotation.SuppressLint("MissingPermission")
    private fun showNotification(context: Context, channelId: String, notificationId: Int, title: String, text: String) {
        createChannel(context)
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // TODO: заменить на свою иконку (см. README)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
