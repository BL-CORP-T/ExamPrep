package ru.examprep.examprep.ui.screens.theory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.SubjectRepository
import ru.examprep.examprep.domain.model.ExamType
import ru.examprep.examprep.domain.model.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TheorySubjectsViewModel(
    private val subjectRepository: SubjectRepository,
    private val currentExamType: () -> ExamType
) : ViewModel() {

    private val _subjects = MutableStateFlow<List<Subject>>(emptyList())
    val subjects: StateFlow<List<Subject>> = _subjects

    init {
        viewModelScope.launch {
            subjectRepository.observeSubjects(currentExamType()).collect { _subjects.value = it }
        }
    }

    companion object {
        fun factory(app: OgeEgePrepApp, currentExamType: () -> ExamType) = viewModelFactory {
            initializer { TheorySubjectsViewModel(app.container.subjectRepository, currentExamType) }
        }
    }
}
