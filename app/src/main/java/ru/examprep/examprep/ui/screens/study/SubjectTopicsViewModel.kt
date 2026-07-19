package ru.examprep.examprep.ui.screens.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.ExamVariantRepository
import ru.examprep.examprep.data.repository.ProgressCalculator
import ru.examprep.examprep.data.repository.QuestionRepository
import ru.examprep.examprep.data.repository.SubjectRepository
import ru.examprep.examprep.domain.model.ExamVariant
import ru.examprep.examprep.domain.model.Topic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class SubjectTopicsViewModel(
    private val subjectRepository: SubjectRepository,
    private val questionRepository: QuestionRepository,
    private val examVariantRepository: ExamVariantRepository,
    private val progressCalculator: ProgressCalculator,
    private val subjectId: String,
    private val currentExamType: () -> ru.examprep.examprep.domain.model.ExamType
) : ViewModel() {

    private val _topics = MutableStateFlow<List<Topic>>(emptyList())
    val topics: StateFlow<List<Topic>> = _topics

    private val _generatedVariant = MutableStateFlow<ExamVariant?>(null)
    val generatedVariant: StateFlow<ExamVariant?> = _generatedVariant

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        viewModelScope.launch {
            subjectRepository.observeTopics(subjectId).collect { topics ->
                _topics.value = progressCalculator.topicsProgress(topics)
            }
        }
    }

    /** Точечная тренировка: генерирует подборку заданий только по выбранной теме. */
    fun practiceTopic(topicId: String, size: Int = 10) {
        viewModelScope.launch {
            runCatching {
                val questions = questionRepository.generateVariantForTopic(topicId, size)
                if (questions.isEmpty()) error("По этой теме пока нет заданий в банке.")
                ExamVariant(
                    id = UUID.randomUUID().toString(),
                    examType = currentExamType(),
                    createdAtMillis = System.currentTimeMillis(),
                    questionIds = questions.map { it.id }
                ).also { examVariantRepository.save(it) }
            }.onSuccess { _generatedVariant.value = it }
                .onFailure { _error.value = it.message }
        }
    }

    fun consumeGeneratedVariant() { _generatedVariant.value = null }
    fun consumeError() { _error.value = null }

    companion object {
        fun factory(app: OgeEgePrepApp, subjectId: String, currentExamType: () -> ru.examprep.examprep.domain.model.ExamType) = viewModelFactory {
            initializer {
                SubjectTopicsViewModel(
                    app.container.subjectRepository,
                    app.container.questionRepository,
                    app.container.examVariantRepository,
                    app.container.progressCalculator,
                    subjectId,
                    currentExamType
                )
            }
        }
    }
}
