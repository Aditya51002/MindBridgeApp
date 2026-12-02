package com.example.mindbridgeapp.feature.chatbot.domain.usecase

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatContextPreferences
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatMessage
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import com.example.mindbridgeapp.feature.chatbot.domain.model.ConversationType
import com.example.mindbridgeapp.feature.chatbot.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetConversationsUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    operator fun invoke(
        userId: String,
        conversationType: ConversationType = ConversationType.WELLNESS
    ): Flow<List<Conversation>> {
        return chatRepository.getConversations(userId, conversationType)
    }
}

class GetChatMessagesUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    operator fun invoke(userId: String, conversationId: String): Flow<List<ChatMessage>> {
        return chatRepository.getMessages(userId, conversationId)
    }
}

class CreateConversationUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(
        userId: String,
        initialTitle: String? = null,
        conversationType: ConversationType = ConversationType.WELLNESS
    ): Result<Conversation> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return chatRepository.createConversation(userId, initialTitle, conversationType)
    }
}

class SendMessageUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(
        userId: String,
        conversationId: String,
        content: String,
        contextPreferences: ChatContextPreferences
    ): Result<ChatMessage> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        if (content.isBlank()) return Result.Error(message = "Message content cannot be empty.")
        return chatRepository.sendMessage(userId, conversationId, content, contextPreferences)
    }
}

class DeleteConversationUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    suspend operator fun invoke(userId: String, conversationId: String): Result<Unit> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return chatRepository.deleteConversation(userId, conversationId)
    }
}
