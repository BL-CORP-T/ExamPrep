package ru.examprep.examprep.ui.screens.tests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.ExamVariantRepository
import ru.examprep.examprep.data.repository.QuestionRepository
import ru.examprep.examprep.domain.model.ExamType
import ru.examprep.examprep.domain.model.ExamVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
    private val currentExamType: () -> ExamType
) : ViewModel() {

    private val _generateState = MutableStateFlow<GenerateState>(GenerateState.Idle)
    val generateState: StateFlow<GenerateState> = _generateState

    private val _completedCount = MutableStateFlow(0)
    val completedCount: StateFlow<Int> = _completedCount

    init {
        viewModelScope.launch {
            examVariantRepository.observeVariants().collect { variants ->
                _completedCount.value = variants.count { it.isCompleted }
            }
        }
    }

    /** Полный вариант КИМ: количество заданий как в реальном ОГЭ/ЕГЭ по предмету. */
    fun generateFullVariant(taskCount: Int = 25) = generate(taskCount)

    /** Быстрый тест — короткая подборка на 10 вопросов. */
    fun generateQuickTest() = generate(10)

    /** Точечная тренировка по одной теме (кнопка "Тематика"). */
    fun generateTopicVariant(topicId: String, size: Int = 10) {
        viewModelScope.launch {
            _generateState.value = GenerateState.Generating
            runCatching {
                val questions = questionRepository.generateVariantForTopic(topicId, size)
                if (questions.isEmpty()) error("По этой теме пока нет заданий в банке.")
                val variant = ExamVariant(
                    id = UUID.randomUUID().toString(),
                    examType = currentExamType(),
                    createdAtMillis = System.currentTimeMillis(),
                    questionIds = questions.map { it.id }
                )
                examVariantRepository.save(variant)
                variant
            }.onSuccess {
                _generateState.value = GenerateState.Done(it)
            }.onFailure {
                _generateState.value = GenerateState.Error(it.message ?: "Не удалось сгенерировать вариант")
            }
        }
    }

    private fun generate(size: Int) {
        viewModelScope.launch {
            _generateState.value = GenerateState.Generating
            runCatching {
                val hasBank = questionRepository.hasLocalBank()
                if (!hasBank) error("Банк заданий пуст. Подключитесь к интернету для первой синхронизации.")
                val questions = questionRepository.generateVariant(currentExamType(), size)
                val variant = ExamVariant(
                    id = UUID.randomUUID().toString(),
                    examType = currentExamType(),
                    createdAtMillis = System.currentTimeMillis(),
                    questionIds = questions.map { it.id }
                )
                examVariantRepository.save(variant)
                variant
            }.onSuccess {
                _generateState.value = GenerateState.Done(it)
            }.onFailure {
                _generateState.value = GenerateState.Error(it.message ?: "Не удалось сгенерировать вариант")
            }
        }
    }

    fun resetState() { _generateState.value = GenerateState.Idle }

    companion object {
        fun factory(app: OgeEgePrepApp, currentExamType: () -> ExamType) = viewModelFactory {
            initializer {
                TestsViewModel(app.container.questionRepository, app.container.examVariantRepository, currentExamType)
            }
        }
    }
}
