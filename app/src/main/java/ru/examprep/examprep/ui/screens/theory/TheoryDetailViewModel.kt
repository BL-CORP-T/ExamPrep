package ru.examprep.examprep.ui.screens.theory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.TheoryRepository
import ru.examprep.examprep.domain.model.Theory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TheoryDetailViewModel(
    theoryRepository: TheoryRepository,
    topicId: String
) : ViewModel() {

    private val _theory = MutableStateFlow<Theory?>(null)
    val theory: StateFlow<Theory?> = _theory

    init {
        viewModelScope.launch {
            theoryRepository.observeTheory(topicId).collect { _theory.value = it }
        }
    }

    companion object {
        fun factory(app: OgeEgePrepApp, topicId: String) = viewModelFactory {
            initializer { TheoryDetailViewModel(app.container.theoryRepository, topicId) }
        }
    }
}
