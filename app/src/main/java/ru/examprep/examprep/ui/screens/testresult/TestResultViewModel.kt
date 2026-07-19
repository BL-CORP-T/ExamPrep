package ru.examprep.examprep.ui.screens.testresult

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.data.repository.ExamVariantRepository
import ru.examprep.examprep.data.repository.ProgressRepository
import ru.examprep.examprep.data.repository.QuestionRepository
import ru.examprep.examprep.domain.model.Question
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class QuestionReview(
    val question: Question,
    val givenAnswer: String?,
    val isCorrect: Boolean
)

data class TestResultUiState(
    val reviews: List<QuestionReview> = emptyList(),
    val scorePercent: Int = 0,
    val isLoading: Boolean = true
)

class TestResultViewModel(
    private val questionRepository: QuestionRepository,
    private val examVariantRepository: ExamVariantRepository,
    private val progressRepository: ProgressRepository,
    private val variantId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(TestResultUiState())
    val uiState: StateFlow<TestResultUiState> = _uiState

    init {
        viewModelScope.launch {
            val variant = examVariantRepository.getById(variantId)
            val questions = variant?.let { questionRepository.getByIds(it.questionIds) } ?: emptyList()
            val latestAnswers = progressRepository.getLatestAnswers(questions.map { it.id })

            val reviews = questions.map { question ->
                val answer = latestAnswers[question.id]
                QuestionReview(
                    question = question,
                    givenAnswer = answer?.givenAnswer,
                    isCorrect = answer?.isCorrect ?: false
                )
            }

            _uiState.value = TestResultUiState(
                reviews = reviews,
                scorePercent = variant?.scorePercent ?: 0,
                isLoading = false
            )
        }
    }

    companion object {
        fun factory(app: OgeEgePrepApp, variantId: String) = viewModelFactory {
            initializer {
                TestResultViewModel(
                    app.container.questionRepository,
                    app.container.examVariantRepository,
                    app.container.progressRepository,
                    variantId
                )
            }
        }
    }
}
