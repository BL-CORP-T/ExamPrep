package ru.examprep.examprep.ui.screens.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.ExamVariantRepository
import ru.examprep.examprep.data.repository.ProgressCalculator
import ru.examprep.examprep.data.repository.SubjectRepository
import ru.examprep.examprep.domain.model.ExamType
import ru.examprep.examprep.domain.model.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StudyViewModel(
    private val subjectRepository: SubjectRepository,
    private val examVariantRepository: ExamVariantRepository,
    private val progressCalculator: ProgressCalculator,
    private val currentExamType: () -> ExamType
) : ViewModel() {

    private val _subjects = MutableStateFlow<List<Subject>>(emptyList())
    val subjects: StateFlow<List<Subject>> = _subjects

    private val _savedVariantsCount = MutableStateFlow(0)
    val savedVariantsCount: StateFlow<Int> = _savedVariantsCount

    init {
        viewModelScope.launch {
            // Никакой тихой сети здесь: только чтение локального банка (Room).
            // Обновление банка с сервера, исключительно через Настройки, с
            // явным подтверждением пользователя (см. BankSyncViewModel).
            subjectRepository.observeSubjects(currentExamType()).collect { subjects ->
                _subjects.value = progressCalculator.subjectsProgress(subjects)
            }
        }
        viewModelScope.launch {
            examVariantRepository.observeVariants().collect { _savedVariantsCount.value = it.size }
        }
    }

    companion object {
        fun factory(app: OgeEgePrepApp, currentExamType: () -> ExamType) = viewModelFactory {
            initializer {
                StudyViewModel(
                    app.container.subjectRepository,
                    app.container.examVariantRepository,
                    app.container.progressCalculator,
                    currentExamType
                )
            }
        }
    }
}
