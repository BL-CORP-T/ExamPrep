package ru.examprep.examprep.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.ProgressCalculator
import ru.examprep.examprep.data.repository.ProgressRepository
import ru.examprep.examprep.domain.model.Achievement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AchievementsViewModel(
    private val progressRepository: ProgressRepository,
    private val progressCalculator: ProgressCalculator
) : ViewModel() {

    private val _achievements = MutableStateFlow<List<Achievement>>(emptyList())
    val achievements: StateFlow<List<Achievement>> = _achievements

    init {
        viewModelScope.launch {
            // Метаданные (название/описание/цель) — из Room, а прогресс/разблокировка
            // пересчитываются каждый раз заново по реальным ответам пользователя.
            val stored = progressRepository.observeAchievements().first()
            _achievements.value = progressCalculator.computeAchievements(stored)
        }
    }

    companion object {
        fun factory(app: OgeEgePrepApp) = viewModelFactory {
            initializer {
                AchievementsViewModel(app.container.progressRepository, app.container.progressCalculator)
            }
        }
    }
}
