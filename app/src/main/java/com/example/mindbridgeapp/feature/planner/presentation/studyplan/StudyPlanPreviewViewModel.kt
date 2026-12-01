package com.example.mindbridgeapp.feature.planner.presentation.studyplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.ProposedStudySession
import com.example.mindbridgeapp.feature.planner.domain.usecase.AcceptStudyPlanUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.GenerateStudyPlanUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.RejectStudyPlanUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StudyPlanPreviewUiState(
    val isLoading: Boolean = false,
    val generatedPlan: GeneratedStudyPlan? = null,
    val errorMessage: String? = null,
    val isAccepted: Boolean = false,
    val isRejected: Boolean = false
)

@HiltViewModel
class StudyPlanPreviewViewModel @Inject constructor(
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val generateStudyPlanUseCase: GenerateStudyPlanUseCase,
    private val acceptStudyPlanUseCase: AcceptStudyPlanUseCase,
    private val rejectStudyPlanUseCase: RejectStudyPlanUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudyPlanPreviewUiState())
    val uiState: StateFlow<StudyPlanPreviewUiState> = _uiState.asStateFlow()

    fun setPreviewPlan(plan: GeneratedStudyPlan) {
        val current = _uiState.value.generatedPlan
        if (current?.planId == plan.planId) return
        _uiState.value = StudyPlanPreviewUiState(
            generatedPlan = plan
        )
    }

    fun generatePlan(requirements: String, availability: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()

            val result = generateStudyPlanUseCase(userId, requirements, availability)
            if (result is Result.Success) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    generatedPlan = result.data,
                    isAccepted = false,
                    isRejected = false
                )
            } else if (result is Result.Error) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.message
                )
            }
        }
    }

    fun updateSession(updatedSession: ProposedStudySession) {
        val currentPlan = _uiState.value.generatedPlan ?: return
        val newSessions = currentPlan.sessions.map { s ->
            if (s.temporaryId == updatedSession.temporaryId) updatedSession else s
        }
        _uiState.value = _uiState.value.copy(
            generatedPlan = currentPlan.copy(sessions = newSessions)
        )
    }

    fun removeSession(temporaryId: String) {
        val currentPlan = _uiState.value.generatedPlan ?: return
        val newSessions = currentPlan.sessions.filter { it.temporaryId != temporaryId }
        _uiState.value = _uiState.value.copy(
            generatedPlan = currentPlan.copy(sessions = newSessions)
        )
    }

    fun acceptPlan() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.isLoading || state.isAccepted) return@launch
            val currentPlan = state.generatedPlan ?: return@launch
            _uiState.value = state.copy(isLoading = true, errorMessage = null)
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()

            val result = acceptStudyPlanUseCase(userId, currentPlan)
            if (result is Result.Success) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isAccepted = true
                )
            } else if (result is Result.Error) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isAccepted = false,
                    errorMessage = result.message
                )
            }
        }
    }

    fun rejectPlan() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.isLoading || state.isRejected) return@launch
            val currentPlan = state.generatedPlan ?: return@launch
            _uiState.value = state.copy(isLoading = true, errorMessage = null)
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()

            val result = rejectStudyPlanUseCase(userId, currentPlan.planId)
            if (result is Result.Success) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    generatedPlan = null,
                    isRejected = true
                )
            } else if (result is Result.Error) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = result.message
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
