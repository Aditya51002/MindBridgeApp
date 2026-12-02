package com.example.mindbridgeapp.feature.chatbot.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatContextPreferences
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatMessage
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import com.example.mindbridgeapp.feature.chatbot.domain.model.ConversationType
import com.example.mindbridgeapp.feature.chatbot.domain.usecase.CreateConversationUseCase
import com.example.mindbridgeapp.feature.chatbot.domain.usecase.DeleteConversationUseCase
import com.example.mindbridgeapp.feature.chatbot.domain.usecase.GetChatMessagesUseCase
import com.example.mindbridgeapp.feature.chatbot.domain.usecase.GetConversationsUseCase
import com.example.mindbridgeapp.feature.chatbot.domain.usecase.SendMessageUseCase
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

data class ChatUiState(
    val activeConversationId: String? = null,
    val isSending: Boolean = false,
    val errorMessage: String? = null,
    val lastFailedMessage: String? = null,
    val contextPreferences: ChatContextPreferences = ChatContextPreferences()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ChatViewModel @Inject constructor(
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val getConversationsUseCase: GetConversationsUseCase,
    private val getChatMessagesUseCase: GetChatMessagesUseCase,
    private val createConversationUseCase: CreateConversationUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val deleteConversationUseCase: DeleteConversationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    val conversations: StateFlow<List<Conversation>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) flowOf(emptyList()) else getConversationsUseCase(userId, ConversationType.WELLNESS)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val currentMessages: StateFlow<List<ChatMessage>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) {
                flowOf(emptyList())
            } else {
                _uiState.flatMapLatest { state ->
                    val convId = state.activeConversationId
                    if (convId.isNullOrEmpty()) flowOf(emptyList())
                    else getChatMessagesUseCase(userId, convId)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun startNewConversation(initialMessage: String? = null) {
        viewModelScope.launch {
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            val result = createConversationUseCase(userId, conversationType = ConversationType.WELLNESS)
            if (result is Result.Success) {
                _uiState.value = _uiState.value.copy(
                    activeConversationId = result.data.id,
                    errorMessage = null
                )
                if (!initialMessage.isNullOrBlank()) {
                    sendMessage(initialMessage)
                }
            } else if (result is Result.Error) {
                _uiState.value = _uiState.value.copy(errorMessage = result.message)
            }
        }
    }

    fun selectConversation(conversationId: String) {
        _uiState.value = _uiState.value.copy(
            activeConversationId = conversationId,
            errorMessage = null
        )
    }

    fun sendMessage(content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSending = true, errorMessage = null)

            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()

            var activeId = _uiState.value.activeConversationId
            if (activeId.isNullOrEmpty()) {
                val createResult = createConversationUseCase(userId, conversationType = ConversationType.WELLNESS)
                if (createResult is Result.Success) {
                    activeId = createResult.data.id
                    _uiState.value = _uiState.value.copy(activeConversationId = activeId)
                } else if (createResult is Result.Error) {
                    _uiState.value = _uiState.value.copy(
                        isSending = false,
                        errorMessage = createResult.message,
                        lastFailedMessage = content
                    )
                    return@launch
                }
            }

            val currentActiveId = activeId
            if (currentActiveId.isNullOrEmpty()) {
                _uiState.value = _uiState.value.copy(isSending = false, errorMessage = "Unable to create chat session.")
                return@launch
            }

            val result = sendMessageUseCase(
                userId = userId,
                conversationId = currentActiveId,
                content = content,
                contextPreferences = _uiState.value.contextPreferences
            )

            if (result is Result.Success) {
                _uiState.value = _uiState.value.copy(
                    activeConversationId = result.data.conversationId,
                    isSending = false,
                    lastFailedMessage = null
                )
            } else if (result is Result.Error) {
                _uiState.value = _uiState.value.copy(
                    isSending = false,
                    errorMessage = result.message,
                    lastFailedMessage = content
                )
            }
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            val session = observeAuthSessionUseCase().first()
            val userId = session.userId.orEmpty()
            deleteConversationUseCase(userId, conversationId)

            if (_uiState.value.activeConversationId == conversationId) {
                _uiState.value = _uiState.value.copy(activeConversationId = null)
            }
        }
    }

    fun toggleMoodContext(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(
            contextPreferences = _uiState.value.contextPreferences.copy(includeMoodSummary = enabled)
        )
    }

    fun toggleAssessmentContext(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(
            contextPreferences = _uiState.value.contextPreferences.copy(includeAssessmentSummary = enabled)
        )
    }

    fun toggleStudyContext(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(
            contextPreferences = _uiState.value.contextPreferences.copy(includeStudySummary = enabled)
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null, lastFailedMessage = null)
    }

    fun retryLastMessage() {
        val failed = _uiState.value.lastFailedMessage ?: return
        clearError()
        sendMessage(failed)
    }
}
