package ru.examprep.examprep.ui.screens.tests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.SubjectRepository
import ru.examprep.examprep.domain.model.ExamType
import ru.examprep.examprep.domain.model.Subject
import ru.examprep.examprep.domain.model.Topic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class SubjectWithTopics(val subject: Subject, val topics: List<Topic>)

class TopicPickerViewModel(
    private val subjectRepository: SubjectRepository,
    private val currentExamType: () -> ExamType
) : ViewModel() {

    private val _groups = MutableStateFlow<List<SubjectWithTopics>>(emptyList())
    val groups: StateFlow<List<SubjectWithTopics>> = _groups

    init {
        viewModelScope.launch {
            val subjects = subjectRepository.observeSubjects(currentExamType()).first()
            _groups.value = subjects.map { subject ->
                SubjectWithTopics(subject, subjectRepository.observeTopics(subject.id).first())
            }
        }
    }

    companion object {
        fun factory(app: OgeEgePrepApp, currentExamType: () -> ExamType) = viewModelFactory {
            initializer { TopicPickerViewModel(app.container.subjectRepository, currentExamType) }
        }
    }
}
