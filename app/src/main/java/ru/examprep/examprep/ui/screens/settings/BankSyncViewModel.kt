package ru.examprep.examprep.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.local.SettingsDataStore
import ru.examprep.examprep.data.repository.BankSyncRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BankSyncUiState(
    val isChecking: Boolean = false,
    val isApplying: Boolean = false,
    val pendingQuestionsCount: Int? = null,
    val pendingRemoteVersion: Int? = null,
    val lastResultMessage: String? = null,
    val errorMessage: String? = null,
    val lastSyncMillis: Long? = null
)

/**
 * Синхронизация банка заданий ТОЛЬКО с согласия пользователя, из одного
 * статического JSON-файла:
 * 1) checkForUpdates() скачивает файл, но не пишет в Room, только
 *    показывает пользователю, сколько заданий найдено и какая версия.
 * 2) confirmApply() вызывается лишь после нажатия "Подтвердить".
 */
class BankSyncViewModel(
    private val bankSyncRepository: BankSyncRepository,
    private val settingsDataStore: SettingsDataStore,
    private val bankUrl: String
) : ViewModel() {

    private val _state = MutableStateFlow(BankSyncUiState())
    val state: StateFlow<BankSyncUiState> = _state

    init {
        viewModelScope.launch {
            settingsDataStore.lastSyncMillis.collect { millis ->
                _state.update { it.copy(lastSyncMillis = millis) }
            }
        }
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            _state.update { it.copy(isChecking = true, errorMessage = null, lastResultMessage = null) }
            runCatching { bankSyncRepository.checkForUpdates(bankUrl) }
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            isChecking = false,
                            pendingQuestionsCount = if (result.hasUpdate) result.questionsCount else null,
                            pendingRemoteVersion = result.remoteVersion,
                            lastResultMessage = if (!result.hasUpdate) "Банк заданий уже актуален (версия ${result.localVersion})" else null
                        )
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isChecking = false,
                            errorMessage = "Не удалось подключиться к серверу: ${e.message ?: "проверьте интернет и ссылку в NetworkModule"}"
                        )
                    }
                }
        }
    }

    /** Пользователь нажал "Подтвердить" в диалоге, то только теперь пишем в Room. */
    fun confirmApply() {
        viewModelScope.launch {
            _state.update { it.copy(isApplying = true) }
            val appliedQuestions = bankSyncRepository.applyPending()
            _state.update {
                it.copy(
                    isApplying = false,
                    pendingQuestionsCount = null,
                    lastResultMessage = "Загружено заданий: $appliedQuestions"
                )
            }
        }
    }

    /** Пользователь нажал "Отмена", то отбрасываем скачанные, но не применённые данные. */
    fun dismissPendingUpdate() {
        bankSyncRepository.clearPending()
        _state.update { it.copy(pendingQuestionsCount = null) }
    }

    fun dismissMessage() {
        _state.update { it.copy(lastResultMessage = null, errorMessage = null) }
    }

    companion object {
        fun factory(app: OgeEgePrepApp, bankUrl: String = ru.examprep.examprep.di.NetworkModule.DEFAULT_BANK_URL) = viewModelFactory {
            initializer {
                BankSyncViewModel(app.container.bankSyncRepository, app.container.settingsDataStore, bankUrl)
            }
        }
    }
}
