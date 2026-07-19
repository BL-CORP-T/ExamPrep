package ru.examprep.examprep.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.remote.AppVersionDto
import ru.examprep.examprep.di.NetworkModule
import ru.examprep.examprep.update.AppUpdateManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class AppUpdateUiState(
    val currentVersionName: String = "",
    val currentVersionCode: Int = 0,
    val isChecking: Boolean = false,
    val isDownloading: Boolean = false,
    val availableUpdate: AppVersionDto? = null,
    val readyToInstall: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

/**
 * Удалённое обновление приложения без Google Play: проверяет app-version.json,
 * скачивает APK по подтверждению пользователя и передаёт его системному
 * установщику. См. AppUpdateManager.
 */
class AppUpdateViewModel(
    private val appUpdateManager: AppUpdateManager,
    private val versionUrl: String
) : ViewModel() {

    private val _state = MutableStateFlow(AppUpdateUiState())
    val state: StateFlow<AppUpdateUiState> = _state

    fun checkForUpdate() {
        viewModelScope.launch {
            _state.update { it.copy(isChecking = true, errorMessage = null, infoMessage = null) }
            runCatching { appUpdateManager.checkForUpdate(versionUrl) }
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            isChecking = false,
                            currentVersionName = result.currentVersionName,
                            currentVersionCode = result.currentVersionCode,
                            availableUpdate = if (result.hasUpdate) result.info else null,
                            infoMessage = if (!result.hasUpdate) "У вас установлена последняя версия (${result.currentVersionName})" else null
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isChecking = false,
                            errorMessage = "Не удалось проверить обновление: ${e.message ?: "проверьте интернет"}"
                        )
                    }
                }
        }
    }

    /** Пользователь подтвердил — скачиваем APK. Установку запускает вызывающий экран после успеха. */
    fun downloadUpdate(onReadyToInstall: (File) -> Unit) {
        val update = _state.value.availableUpdate ?: return
        viewModelScope.launch {
            _state.update { it.copy(isDownloading = true, errorMessage = null) }
            runCatching { appUpdateManager.downloadApk(update.apkUrl) }
                .onSuccess { file ->
                    _state.update { it.copy(isDownloading = false, readyToInstall = true) }
                    onReadyToInstall(file)
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isDownloading = false, errorMessage = "Не удалось скачать обновление: ${e.message ?: "ошибка сети"}")
                    }
                }
        }
    }

    fun dismissUpdate() {
        _state.update { it.copy(availableUpdate = null, readyToInstall = false) }
    }

    fun dismissMessage() {
        _state.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    companion object {
        fun factory(app: OgeEgePrepApp, versionUrl: String = NetworkModule.DEFAULT_APP_VERSION_URL) = viewModelFactory {
            initializer { AppUpdateViewModel(app.container.appUpdateManager, versionUrl) }
        }
    }
}
