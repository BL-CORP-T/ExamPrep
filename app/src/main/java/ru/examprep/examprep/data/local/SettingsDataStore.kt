package ru.examprep.examprep.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import ru.examprep.examprep.domain.model.ExamType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val NOTIFICATIONS = booleanPreferencesKey("notifications")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val EXAM_TYPE = stringPreferencesKey("exam_type")
        val SEED_VERSION = intPreferencesKey("seed_version")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
        val BANK_VERSION = intPreferencesKey("bank_version")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }

    val userName: Flow<String> = context.dataStore.data.map { it[Keys.USER_NAME] ?: "Пользователь" }
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.NOTIFICATIONS] ?: true }
    val dailyReminderEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.DAILY_REMINDER] ?: true }
    val soundEffectsEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.SOUND_EFFECTS] ?: true }
    val darkThemeEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.DARK_THEME] ?: false }
    val examType: Flow<ExamType> = context.dataStore.data.map {
        ExamType.valueOf(it[Keys.EXAM_TYPE] ?: ExamType.OGE.name)
    }
    val seedVersion: Flow<Int> = context.dataStore.data.map { it[Keys.SEED_VERSION] ?: 0 }
    val lastSyncMillis: Flow<Long?> = context.dataStore.data.map { it[Keys.LAST_SYNC_MILLIS] }
    val bankVersion: Flow<Int> = context.dataStore.data.map { it[Keys.BANK_VERSION] ?: 0 }
    val reminderHour: Flow<Int> = context.dataStore.data.map { it[Keys.REMINDER_HOUR] ?: 15 }
    val reminderMinute: Flow<Int> = context.dataStore.data.map { it[Keys.REMINDER_MINUTE] ?: 0 }

    suspend fun setUserName(name: String) { context.dataStore.edit { it[Keys.USER_NAME] = name } }
    suspend fun setNotifications(enabled: Boolean) { context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled } }
    suspend fun setDailyReminder(enabled: Boolean) { context.dataStore.edit { it[Keys.DAILY_REMINDER] = enabled } }
    suspend fun setSoundEffects(enabled: Boolean) { context.dataStore.edit { it[Keys.SOUND_EFFECTS] = enabled } }
    suspend fun setDarkTheme(enabled: Boolean) { context.dataStore.edit { it[Keys.DARK_THEME] = enabled } }
    suspend fun setExamType(examType: ExamType) { context.dataStore.edit { it[Keys.EXAM_TYPE] = examType.name } }
    suspend fun setSeedVersion(version: Int) { context.dataStore.edit { it[Keys.SEED_VERSION] = version } }
    suspend fun setLastSyncMillis(millis: Long) { context.dataStore.edit { it[Keys.LAST_SYNC_MILLIS] = millis } }
    suspend fun setBankVersion(version: Int) { context.dataStore.edit { it[Keys.BANK_VERSION] = version } }
    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }
}
