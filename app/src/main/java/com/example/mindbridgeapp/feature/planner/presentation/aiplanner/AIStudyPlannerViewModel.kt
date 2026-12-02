package com.example.mindbridgeapp.feature.planner.presentation.aiplanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import com.example.mindbridgeapp.feature.chatbot.domain.model.ConversationType
import com.example.mindbridgeapp.feature.chatbot.domain.usecase.CreateConversationUseCase
import com.example.mindbridgeapp.feature.chatbot.domain.usecase.DeleteConversationUseCase
import com.example.mindbridgeapp.feature.chatbot.domain.usecase.GetConversationsUseCase
import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.ProposedStudySession
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.Subject
import com.example.mindbridgeapp.feature.planner.domain.repository.PlannerRepository
import com.example.mindbridgeapp.feature.planner.domain.repository.StudyPlanRepository
import com.example.mindbridgeapp.feature.planner.domain.usecase.AcceptStudyPlanUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.GenerateStudyPlanUseCase
import com.example.mindbridgeapp.feature.planner.domain.usecase.RejectStudyPlanUseCase
import com.example.mindbridgeapp.feature.planner.presentation.studyplan.StudyPlanPreviewUiState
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

data class AIStudyPlannerUiState(
    val activeConversationId: String? = null,
    val previewState: StudyPlanPreviewUiState = StudyPlanPreviewUiState()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AIStudyPlannerViewModel @Inject constructor(
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val getConversationsUseCase: GetConversationsUseCase,
    private val createConversationUseCase: CreateConversationUseCase,
    private val deleteConversationUseCase: DeleteConversationUseCase,
    private val generateStudyPlanUseCase: GenerateStudyPlanUseCase,
    private val acceptStudyPlanUseCase: AcceptStudyPlanUseCase,
    private val rejectStudyPlanUseCase: RejectStudyPlanUseCase,
    private val studyPlanRepository: StudyPlanRepository,
    private val plannerRepository: PlannerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AIStudyPlannerUiState())
    val uiState: StateFlow<AIStudyPlannerUiState> = _uiState.asStateFlow()

    val studyConversations: StateFlow<List<Conversation>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) flowOf(emptyList())
            else getConversationsUseCase(userId, ConversationType.STUDY_PLANNER)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val subjects: StateFlow<List<Subject>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) flowOf(emptyList()) else plannerRepository.getSubjects(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val previousPlans: StateFlow<List<StudyPlan>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) flowOf(emptyList()) else studyPlanRepository.getStudyPlans(userId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun startNewPlanSession() {
        viewModelScope.launch {
            val userId = observeAuthSessionUseCase().first().userId.orEmpty()
            val result = createConversationUseCase(
                userId = userId,
                initialTitle = "Study Plan Session",
                conversationType = ConversationType.STUDY_PLANNER
            )
            if (result is Result.Success) {
                _uiState.value = AIStudyPlannerUiState(
                    activeConversationId = result.data.id,
                    previewState = StudyPlanPreviewUiState()
                )
            } else if (result is Result.Error) {
                _uiState.value = _uiState.value.copy(
                    previewState = _uiState.value.previewState.copy(errorMessage = result.message)
                )
            }
        }
    }

    fun selectConversation(conversationId: String) {
        _uiState.value = _uiState.value.copy(
            activeConversationId = conversationId,
            previewState = _uiState.value.previewState.copy(errorMessage = null)
        )
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            val userId = observeAuthSessionUseCase().first().userId.orEmpty()
            deleteConversationUseCase(userId, conversationId)
            if (_uiState.value.activeConversationId == conversationId) {
                _uiState.value = _uiState.value.copy(activeConversationId = null)
            }
        }
    }

    fun generatePlan(
        selectedSubjectNames: List<String>,
        examDate: String,
        requirements: String,
        availability: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                previewState = StudyPlanPreviewUiState(isLoading = true)
            )
            val userId = observeAuthSessionUseCase().first().userId.orEmpty()

            if (_uiState.value.activeConversationId.isNullOrEmpty()) {
                val created = createConversationUseCase(
                    userId = userId,
                    initialTitle = selectedSubjectNames.firstOrNull()?.let { "$it Plan" } ?: "Study Plan",
                    conversationType = ConversationType.STUDY_PLANNER
                )
                if (created is Result.Success) {
                    _uiState.value = _uiState.value.copy(activeConversationId = created.data.id)
                }
            }

            val enrichedRequirements = buildString {
                if (selectedSubjectNames.isNotEmpty()) {
                    append("Subjects: ${selectedSubjectNames.joinToString(", ")}. ")
                }
                if (examDate.isNotBlank()) {
                    append("Exam Date: ${examDate.trim()}. ")
                }
                append(requirements.trim())
            }.trim()

            when (val result = generateStudyPlanUseCase(userId, enrichedRequirements, availability.trim())) {
                is Result.Success -> {
                    val plan = result.data.copy(
                        subject = result.data.subject ?: selectedSubjectNames.joinToString(", ").ifBlank { null },
                        examDate = result.data.examDate ?: examDate.trim().ifBlank { null }
                    )
                    _uiState.value = _uiState.value.copy(
                        previewState = StudyPlanPreviewUiState(
                            isLoading = false,
                            generatedPlan = plan
                        )
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        previewState = _uiState.value.previewState.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    )
                }
                else -> Unit
            }
        }
    }

    fun updateSession(updatedSession: ProposedStudySession) {
        val currentPlan = _uiState.value.previewState.generatedPlan ?: return
        val newSessions = currentPlan.sessions.map { s ->
            if (s.temporaryId == updatedSession.temporaryId) updatedSession else s
        }
        _uiState.value = _uiState.value.copy(
            previewState = _uiState.value.previewState.copy(
                generatedPlan = currentPlan.copy(sessions = newSessions),
                errorMessage = null
            )
        )
    }

    fun removeSession(temporaryId: String) {
        val currentPlan = _uiState.value.previewState.generatedPlan ?: return
        val newSessions = currentPlan.sessions.filter { it.temporaryId != temporaryId }
        _uiState.value = _uiState.value.copy(
            previewState = _uiState.value.previewState.copy(
                generatedPlan = currentPlan.copy(sessions = newSessions),
                errorMessage = null
            )
        )
    }

    fun acceptPlan() {
        viewModelScope.launch {
            val preview = _uiState.value.previewState
            if (preview.isLoading || preview.isAccepted) return@launch
            val plan = preview.generatedPlan ?: return@launch
            _uiState.value = _uiState.value.copy(
                previewState = preview.copy(isLoading = true, errorMessage = null)
            )
            val userId = observeAuthSessionUseCase().first().userId.orEmpty()
            when (val result = acceptStudyPlanUseCase(userId, plan)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        previewState = _uiState.value.previewState.copy(
                            isLoading = false,
                            isAccepted = true,
                            isRejected = false
                        )
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        previewState = _uiState.value.previewState.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    )
                }
                else -> Unit
            }
        }
    }

    fun rejectPlan() {
        viewModelScope.launch {
            val preview = _uiState.value.previewState
            val plan = preview.generatedPlan ?: return@launch
            val userId = observeAuthSessionUseCase().first().userId.orEmpty()
            rejectStudyPlanUseCase(userId, plan.planId)
            _uiState.value = _uiState.value.copy(
                previewState = preview.copy(
                    isRejected = true,
                    isAccepted = false,
                    errorMessage = null
                )
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(
            previewState = _uiState.value.previewState.copy(errorMessage = null)
        )
    }
}
