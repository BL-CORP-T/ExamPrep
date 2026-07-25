package ru.examprep.examprep.ui.screens.theory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.SubjectRepository
import ru.examprep.examprep.data.repository.TheoryRepository
import ru.examprep.examprep.domain.model.Topic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class TheoryTopicItem(val topic: Topic, val hasTheory: Boolean)

class TheoryTopicsViewModel(
    private val subjectRepository: SubjectRepository,
    private val theoryRepository: TheoryRepository,
    private val subjectId: String
) : ViewModel() {

    private val _items = MutableStateFlow<List<TheoryTopicItem>>(emptyList())
    val items: StateFlow<List<TheoryTopicItem>> = _items

    init {
        viewModelScope.launch {
            subjectRepository.observeTopics(subjectId).collect { topics ->
                val available = theoryRepository.getAvailableTopicIds(subjectId)
                _items.value = topics.map { TheoryTopicItem(it, available.contains(it.id)) }
            }
        }
    }

    companion object {
        fun factory(app: OgeEgePrepApp, subjectId: String) = viewModelFactory {
            initializer {
                TheoryTopicsViewModel(app.container.subjectRepository, app.container.theoryRepository, subjectId)
            }
        }
    }
}
