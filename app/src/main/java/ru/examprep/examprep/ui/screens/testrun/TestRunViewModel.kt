package ru.examprep.examprep.ui.screens.testrun

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.ExamVariantRepository
import ru.examprep.examprep.data.repository.NotesRepository
import ru.examprep.examprep.data.repository.ProgressCalculator
import ru.examprep.examprep.data.repository.ProgressRepository
import ru.examprep.examprep.data.repository.QuestionRepository
import ru.examprep.examprep.domain.model.Question
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TestRunUiState(
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswer: String? = null,
    val isChecked: Boolean = false,
    val isCorrect: Boolean = false,
    val correctCount: Int = 0,
    val isFinished: Boolean = false,
    val noteText: String = ""
) {
    val currentQuestion: Question? get() = questions.getOrNull(currentIndex)
    val progressFraction: Float get() = if (questions.isEmpty()) 0f else (currentIndex) / questions.size.toFloat()
}

class TestRunViewModel(
    private val questionRepository: QuestionRepository,
    private val examVariantRepository: ExamVariantRepository,
    private val progressRepository: ProgressRepository,
    private val progressCalculator: ProgressCalculator,
    private val notesRepository: NotesRepository,
    private val variantId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(TestRunUiState())
    val uiState: StateFlow<TestRunUiState> = _uiState.asStateFlow()

    private val sessionStartMillis = System.currentTimeMillis()
    private var saveNoteJob: Job? = null

    init {
        viewModelScope.launch {
            val variant = examVariantRepository.getById(variantId)
            val questions = variant?.let { questionRepository.getByIds(it.questionIds) } ?: emptyList()
            val firstNote = questions.firstOrNull()?.let { notesRepository.getNote(it.id) } ?: ""
            _uiState.value = TestRunUiState(questions = questions, noteText = firstNote)
        }
    }

    /** Пользователь выбрал вариант ответа (для заданий с выбором). */
    fun selectAnswer(optionId: String) {
        if (_uiState.value.isChecked) return
        _uiState.value = _uiState.value.copy(selectedAnswer = optionId)
    }

    /** Пользователь ввёл краткий ответ (для заданий части 1). */
    fun setShortAnswer(text: String) {
        if (_uiState.value.isChecked) return
        _uiState.value = _uiState.value.copy(selectedAnswer = text)
    }

    /** Пользователь печатает в черновике, сохраняем с небольшой задержкой */
    fun updateNote(text: String) {
        val questionId = _uiState.value.currentQuestion?.id ?: return
        _uiState.value = _uiState.value.copy(noteText = text)
        saveNoteJob?.cancel()
        saveNoteJob = viewModelScope.launch {
            delay(400)
            notesRepository.saveNote(questionId, text)
        }
    }

    /** Проверка ответа сразу же, с объяснением решения. */
    fun checkAnswer() {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        val given = state.selectedAnswer ?: return

        val correct = if (question.options.isNotEmpty()) {
            question.options.firstOrNull { it.id == given }?.isCorrect == true
        } else {
            given.trim().equals(question.correctShortAnswer?.trim(), ignoreCase = true)
        }

        viewModelScope.launch {
            progressRepository.recordAnswer(question.id, given, correct)
        }

        _uiState.value = state.copy(
            isChecked = true,
            isCorrect = correct,
            correctCount = state.correctCount + if (correct) 1 else 0
        )
    }

    fun nextQuestion() {
        val state = _uiState.value
        flushPendingNote(state)

        val nextIndex = state.currentIndex + 1
        if (nextIndex >= state.questions.size) {
            _uiState.value = state.copy(isFinished = true)
            viewModelScope.launch {
                progressRepository.recordStudySession(sessionStartMillis, System.currentTimeMillis())
                val scorePercent = if (state.questions.isEmpty()) 0
                    else (state.correctCount * 100) / state.questions.size
                examVariantRepository.markCompleted(variantId, scorePercent)
                progressCalculator.computeAchievements()
            }
        } else {
            val nextQuestionId = state.questions[nextIndex].id
            _uiState.value = state.copy(
                currentIndex = nextIndex,
                selectedAnswer = null,
                isChecked = false,
                isCorrect = false,
                noteText = ""
            )
            viewModelScope.launch {
                val note = notesRepository.getNote(nextQuestionId)
                if (_uiState.value.currentIndex == nextIndex) {
                    _uiState.value = _uiState.value.copy(noteText = note)
                }
            }
        }
    }

    /** Досрочно сохраняет черновик текущего задания (минуя debounce), вызывается перед переходом дальше. */
    private fun flushPendingNote(state: TestRunUiState) {
        val questionId = state.currentQuestion?.id ?: return
        saveNoteJob?.cancel()
        viewModelScope.launch { notesRepository.saveNote(questionId, state.noteText) }
    }

    override fun onCleared() {
        super.onCleared()
        flushPendingNote(_uiState.value)
    }

    companion object {
        fun factory(app: OgeEgePrepApp, variantId: String) = viewModelFactory {
            initializer {
                TestRunViewModel(
                    app.container.questionRepository,
                    app.container.examVariantRepository,
                    app.container.progressRepository,
                    app.container.progressCalculator,
                    app.container.notesRepository,
                    variantId
                )
            }
        }
    }
}
