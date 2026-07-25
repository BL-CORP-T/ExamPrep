package ru.examprep.examprep.ui.screens.tests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.ExamVariantRepository
import ru.examprep.examprep.data.repository.QuestionRepository
import ru.examprep.examprep.data.repository.SubjectRepository
import ru.examprep.examprep.domain.model.ExamType
import ru.examprep.examprep.domain.model.ExamVariant
import ru.examprep.examprep.domain.model.Subject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

sealed class GenerateState {
    data object Idle : GenerateState()
    data object Generating : GenerateState()
    data class Done(val variant: ExamVariant) : GenerateState()
    data class Error(val message: String) : GenerateState()
}

class TestsViewModel(
    private val questionRepository: QuestionRepository,
    private val examVariantRepository: ExamVariantRepository,
    private val subjectRepository: SubjectRepository,
    private val currentExamType: () -> ExamType
) : ViewModel() {

    private val _generateState = MutableStateFlow<GenerateState>(GenerateState.Idle)
    val generateState: StateFlow<GenerateState> = _generateState

    private val _completedCount = MutableStateFlow(0)
    val completedCount: StateFlow<Int> = _completedCount

    private val _subjects = MutableStateFlow<List<Subject>>(emptyList())
    val subjects: StateFlow<List<Subject>> = _subjects

    private val _selectedSubjectId = MutableStateFlow<String?>(null)
    val selectedSubjectId: StateFlow<String?> = _selectedSubjectId

    init {
        viewModelScope.launch {
            examVariantRepository.observeVariants().collect { variants ->
                _completedCount.value = variants.count { it.isCompleted }
            }
        }
        viewModelScope.launch {
            subjectRepository.observeSubjects(currentExamType()).collect { subjects ->
                _subjects.value = subjects
                // По умолчанию выбираем первый предмет, чтобы не заставлять
                // пользователя обязательно тапать по выбору для типового случая.
                if (_selectedSubjectId.value == null && subjects.isNotEmpty()) {
                    _selectedSubjectId.value = subjects.first().id
                }
            }
        }
    }

    fun selectSubject(subjectId: String) {
        _selectedSubjectId.value = subjectId
    }

    /**
     * Сгенерированный вариант КИМ по выбранному предмету: в порядке номеров как в реальном ОГЭ/ЕГЭ.
     */
    fun generateFullVariant() {
        val subjectId = _selectedSubjectId.value
        viewModelScope.launch {
            _generateState.value = GenerateState.Generating
            runCatching {
                if (subjectId == null) error("Сначала выберите предмет")
                val hasBank = questionRepository.hasLocalBank()
                if (!hasBank) error("Банк заданий пуст. Подключитесь к интернету для первой синхронизации.")
                val topics = subjectRepository.observeTopics(subjectId).first()
                if (topics.isEmpty()) error("По этому предмету пока нет тем в банке.")
                val questions = questionRepository.generateRealVariant(topics)
                if (questions.isEmpty()) error("По этому предмету пока нет заданий в банке.")
                saveVariant(questions.map { it.id })
            }.onSuccess {
                _generateState.value = GenerateState.Done(it)
            }.onFailure {
                _generateState.value = GenerateState.Error(it.message ?: "Не удалось сгенерировать вариант")
            }
        }
    }

    /** Быстрый тест по выбранному предмету, короткая случайная подборка на 10 вопросов (не привязана к кодификатору). */
    fun generateQuickTest() {
        val subjectId = _selectedSubjectId.value
        viewModelScope.launch {
            _generateState.value = GenerateState.Generating
            runCatching {
                if (subjectId == null) error("Сначала выберите предмет")
                val hasBank = questionRepository.hasLocalBank()
                if (!hasBank) error("Банк заданий пуст. Подключитесь к интернету для первой синхронизации.")
                val questions = questionRepository.generateVariantForSubject(subjectId, 10)
                if (questions.isEmpty()) error("По этому предмету пока нет заданий в банке.")
                saveVariant(questions.map { it.id })
            }.onSuccess {
                _generateState.value = GenerateState.Done(it)
            }.onFailure {
                _generateState.value = GenerateState.Error(it.message ?: "Не удалось сгенерировать вариант")
            }
        }
    }

    /** Точечная тренировка по одной теме (кнопка "Тематика"), тема уже однозначно определяет предмет. */
    fun generateTopicVariant(topicId: String, size: Int = 10) {
        viewModelScope.launch {
            _generateState.value = GenerateState.Generating
            runCatching {
                val questions = questionRepository.generateVariantForTopic(topicId, size)
                if (questions.isEmpty()) error("По этой теме пока нет заданий в банке.")
                saveVariant(questions.map { it.id })
            }.onSuccess {
                _generateState.value = GenerateState.Done(it)
            }.onFailure {
                _generateState.value = GenerateState.Error(it.message ?: "Не удалось сгенерировать вариант")
            }
        }
    }

    private suspend fun saveVariant(questionIds: List<String>): ExamVariant {
        val variant = ExamVariant(
            id = UUID.randomUUID().toString(),
            examType = currentExamType(),
            createdAtMillis = System.currentTimeMillis(),
            questionIds = questionIds
        )
        examVariantRepository.save(variant)
        return variant
    }

    fun resetState() { _generateState.value = GenerateState.Idle }

    companion object {
        fun factory(app: OgeEgePrepApp, currentExamType: () -> ExamType) = viewModelFactory {
            initializer {
                TestsViewModel(
                    app.container.questionRepository,
                    app.container.examVariantRepository,
                    app.container.subjectRepository,
                    currentExamType
                )
            }
        }
    }
}
