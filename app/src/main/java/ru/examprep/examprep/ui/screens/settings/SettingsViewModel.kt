package ru.examprep.examprep.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.local.SettingsDataStore
import ru.examprep.examprep.domain.model.ExamType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class SettingsViewModel(private val store: SettingsDataStore) : ViewModel() {
    val userName: Flow<String> = store.userName
    val notifications: Flow<Boolean> = store.notificationsEnabled
    val dailyReminder: Flow<Boolean> = store.dailyReminderEnabled
    val soundEffects: Flow<Boolean> = store.soundEffectsEnabled
    val darkTheme: Flow<Boolean> = store.darkThemeEnabled
    val examType: Flow<ExamType> = store.examType

    fun setUserName(name: String) = viewModelScope.launch { store.setUserName(name) }
    fun setNotifications(v: Boolean) = viewModelScope.launch { store.setNotifications(v) }
    fun setDailyReminder(v: Boolean) = viewModelScope.launch { store.setDailyReminder(v) }
    fun setSoundEffects(v: Boolean) = viewModelScope.launch { store.setSoundEffects(v) }
    fun setDarkTheme(v: Boolean) = viewModelScope.launch { store.setDarkTheme(v) }
    fun setExamType(type: ExamType) = viewModelScope.launch { store.setExamType(type) }

    companion object {
        fun factory(app: OgeEgePrepApp) = viewModelFactory {
            initializer { SettingsViewModel(app.container.settingsDataStore) }
        }
    }
}
