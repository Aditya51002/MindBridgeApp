package com.example.mindbridgeapp.feature.assessment.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentResultDomain
import com.example.mindbridgeapp.feature.assessment.domain.model.Question
import com.example.mindbridgeapp.feature.assessment.domain.usecase.GetAssessmentByIdUseCase
import com.example.mindbridgeapp.feature.assessment.domain.usecase.GetAssessmentHistoryUseCase
import com.example.mindbridgeapp.feature.assessment.domain.usecase.GetLatestAssessmentUseCase
import com.example.mindbridgeapp.feature.assessment.domain.usecase.GetQuestionnaireUseCase
import com.example.mindbridgeapp.feature.assessment.domain.usecase.SubmitAssessmentUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuestionnaireUiState(
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = emptyMap(), // questionId -> score
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AssessmentViewModel @Inject constructor(
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val getQuestionnaireUseCase: GetQuestionnaireUseCase,
    private val getLatestAssessmentUseCase: GetLatestAssessmentUseCase,
    private val getAssessmentByIdUseCase: GetAssessmentByIdUseCase,
    private val getAssessmentHistoryUseCase: GetAssessmentHistoryUseCase,
    private val submitAssessmentUseCase: SubmitAssessmentUseCase
) : ViewModel() {

    private val _questionnaireState = MutableStateFlow(QuestionnaireUiState())
    val questionnaireState: StateFlow<QuestionnaireUiState> = _questionnaireState.asStateFlow()

    private val _submissionResult = MutableStateFlow<Result<AssessmentResultDomain>?>(null)
    val submissionResult: StateFlow<Result<AssessmentResultDomain>?> = _submissionResult.asStateFlow()

    val latestAssessment: StateFlow<AssessmentResultDomain?> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) flowOf(null) else getLatestAssessmentUseCase(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val assessmentHistory: StateFlow<List<AssessmentResultDomain>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) flowOf(emptyList()) else getAssessmentHistoryUseCase(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun startNewAssessment() {
        val questions = getQuestionnaireUseCase()
        _questionnaireState.value = QuestionnaireUiState(
            questions = questions,
            currentQuestionIndex = 0,
            selectedAnswers = emptyMap()
        )
        _submissionResult.value = null
    }

    fun selectAnswer(questionId: String, score: Int) {
        val currentAnswers = _questionnaireState.value.selectedAnswers.toMutableMap()
        currentAnswers[questionId] = score
        _questionnaireState.value = _questionnaireState.value.copy(
            selectedAnswers = currentAnswers,
            errorMessage = null
        )
    }

    fun nextQuestion() {
        val state = _questionnaireState.value
        if (state.currentQuestionIndex < state.questions.size - 1) {
            _questionnaireState.value = state.copy(currentQuestionIndex = state.currentQuestionIndex + 1)
        }
    }

    fun previousQuestion() {
        val state = _questionnaireState.value
        if (state.currentQuestionIndex > 0) {
            _questionnaireState.value = state.copy(currentQuestionIndex = state.currentQuestionIndex - 1)
        }
    }

    fun jumpToQuestion(index: Int) {
        val state = _questionnaireState.value
        if (index in state.questions.indices) {
            _questionnaireState.value = state.copy(currentQuestionIndex = index)
        }
    }

    fun submitAssessment(onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            _questionnaireState.value = _questionnaireState.value.copy(isSubmitting = true)
            _submissionResult.value = Result.Loading

            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()

            val result = submitAssessmentUseCase(userId, _questionnaireState.value.selectedAnswers)
            _submissionResult.value = result

            when (result) {
                is Result.Success -> {
                    _questionnaireState.value = _questionnaireState.value.copy(isSubmitting = false)
                    onSuccess(result.data.id)
                }
                is Result.Error -> {
                    _questionnaireState.value = _questionnaireState.value.copy(
                        isSubmitting = false,
                        errorMessage = result.message ?: "Failed to submit assessment."
                    )
                }
                is Result.Loading -> {}
            }
        }
    }

    fun getAssessmentById(assessmentId: String): StateFlow<AssessmentResultDomain?> {
        return observeAuthSessionUseCase()
            .flatMapLatest { session ->
                val userId = session.userId.orEmpty()
                if (userId.isEmpty()) flowOf(null) else getAssessmentByIdUseCase(userId, assessmentId)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )
    }
}
