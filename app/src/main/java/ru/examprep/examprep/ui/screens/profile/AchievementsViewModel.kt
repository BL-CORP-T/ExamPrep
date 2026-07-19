package ru.examprep.examprep.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.ProgressCalculator
import ru.examprep.examprep.domain.model.Achievement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AchievementsViewModel(
    private val progressCalculator: ProgressCalculator
) : ViewModel() {

    private val _achievements = MutableStateFlow<List<Achievement>>(emptyList())
    val achievements: StateFlow<List<Achievement>> = _achievements

    init {
        viewModelScope.launch {
            // Прогресс/разблокировка пересчитываются заново по реальным ответам
            // пользователя; заодно шлётся уведомление за новые разблокировки.
            _achievements.value = progressCalculator.computeAchievements()
        }
    }

    companion object {
        fun factory(app: OgeEgePrepApp) = viewModelFactory {
            initializer { AchievementsViewModel(app.container.progressCalculator) }
        }
    }
}
