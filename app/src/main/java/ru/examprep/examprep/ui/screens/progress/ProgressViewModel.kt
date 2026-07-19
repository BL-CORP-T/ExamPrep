package ru.examprep.examprep.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.ProgressCalculator
import ru.examprep.examprep.data.repository.ProgressRepository
import ru.examprep.examprep.data.repository.SubjectRepository
import ru.examprep.examprep.domain.model.ExamType
import ru.examprep.examprep.domain.model.UserProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProgressViewModel(
    private val subjectRepository: SubjectRepository,
    private val progressRepository: ProgressRepository,
    private val progressCalculator: ProgressCalculator,
    private val currentExamType: () -> ExamType
) : ViewModel() {

    private val _progress = MutableStateFlow(UserProgress(0, emptyMap(), 0, 0, 0, emptyMap()))
    val progress: StateFlow<UserProgress> = _progress

    init {
        viewModelScope.launch {
            subjectRepository.observeSubjects(currentExamType()).collect { subjects ->
                val withProgress = progressCalculator.subjectsProgress(subjects)
                val bySubject = withProgress.associate { it.name to it.progressPercent }
                val overall = if (withProgress.isEmpty()) 0 else withProgress.sumOf { it.progressPercent } / withProgress.size
                _progress.value = _progress.value.copy(overallPercent = overall, subjectProgress = bySubject)
            }
        }
    }

    companion object {
        fun factory(app: OgeEgePrepApp, currentExamType: () -> ExamType) = viewModelFactory {
            initializer {
                ProgressViewModel(
                    app.container.subjectRepository,
                    app.container.progressRepository,
                    app.container.progressCalculator,
                    currentExamType
                )
            }
        }
    }
}
