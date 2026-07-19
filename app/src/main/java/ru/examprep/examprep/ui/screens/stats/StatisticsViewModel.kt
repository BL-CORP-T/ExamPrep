package ru.examprep.examprep.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.ProgressRepository
import ru.examprep.examprep.data.repository.StudyStatistics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StatisticsViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    private val _stats = MutableStateFlow(
        StudyStatistics(0, 0, 0, emptyMap(), emptyMap())
    )
    val stats: StateFlow<StudyStatistics> = _stats

    init {
        viewModelScope.launch {
            _stats.value = progressRepository.getStatistics()
        }
    }

    companion object {
        fun factory(app: OgeEgePrepApp) = viewModelFactory {
            initializer { StatisticsViewModel(app.container.progressRepository) }
        }
    }
}
