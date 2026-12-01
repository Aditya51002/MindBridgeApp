package com.example.mindbridgeapp.feature.chatbot.data.repository

import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.data.local.dao.ChatDao
import com.example.mindbridgeapp.data.local.entity.ChatMessageEntity
import com.example.mindbridgeapp.data.local.entity.ConversationEntity
import com.example.mindbridgeapp.feature.chatbot.data.mapper.toDomain
import com.example.mindbridgeapp.feature.chatbot.data.remote.AIApiService
import com.example.mindbridgeapp.feature.chatbot.data.remote.ContextPayloadDto
import com.example.mindbridgeapp.feature.chatbot.data.remote.CreateConversationRequest
import com.example.mindbridgeapp.feature.chatbot.data.remote.MockAIGateway
import com.example.mindbridgeapp.feature.chatbot.data.remote.SendMessageRequest
import com.example.mindbridgeapp.feature.chatbot.domain.context.ChatContextBuilder
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatContextPreferences
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatMessage
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import com.example.mindbridgeapp.feature.chatbot.domain.model.MessageRole
import com.example.mindbridgeapp.feature.chatbot.domain.repository.ChatRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val chatDao: ChatDao,
    private val apiService: AIApiService,
    private val contextBuilder: ChatContextBuilder
) : ChatRepository {

    override fun getConversations(userId: String): Flow<List<Conversation>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return chatDao.getConversationsForUser(userId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getMessages(userId: String, conversationId: String): Flow<List<ChatMessage>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return chatDao.getMessagesForConversation(conversationId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun createConversation(
        userId: String,
        initialTitle: String?
    ): Result<Conversation> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                val title = initialTitle ?: "Wellness Chat"
                val conversationId = UUID.randomUUID().toString()

                val entity = ConversationEntity(
                    id = conversationId,
                    userId = userId,
                    title = title,
                    createdAt = now,
                    updatedAt = now
                )

                chatDao.insertConversation(entity)

                // Attempt remote creation safely
                try {
                    apiService.createConversation(CreateConversationRequest(title))
                } catch (_: Throwable) {
                    // Offline fallback
                }

                Result.Success(entity.toDomain())
            } catch (e: Throwable) {
                Result.Error(e, "Failed to create conversation: ${e.message}")
            }
        }
    }

    override suspend fun sendMessage(
        userId: String,
        conversationId: String,
        content: String,
        contextPreferences: ChatContextPreferences
    ): Result<ChatMessage> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return withContext(Dispatchers.IO) {
            try {
                if (content.isBlank()) {
                    return@withContext Result.Error(message = "Message cannot be empty.")
                }

                val now = System.currentTimeMillis()
                val userMsgId = UUID.randomUUID().toString()

                // Save user message locally
                val userMessageEntity = ChatMessageEntity(
                    id = userMsgId,
                    conversationId = conversationId,
                    userId = userId,
                    role = MessageRole.USER.value,
                    content = content.trim(),
                    createdAt = now
                )
                chatDao.insertMessage(userMessageEntity)

                // Update conversation timestamp
                val conversation = chatDao.getConversationById(conversationId, userId).first()
                if (conversation != null) {
                    chatDao.updateConversation(conversation.copy(updatedAt = now))
                }

                // Build context summary
                val contextSummary = try {
                    contextBuilder.buildContextSummary(
                        userId = userId,
                        preferences = contextPreferences,
                        todayLocalDate = DateUtils.getTodayLocalDate()
                    )
                } catch (_: Throwable) {
                    null
                }

                var assistantContent: String? = null

                // Attempt API Call safely
                try {
                    val apiResponse = apiService.sendMessage(
                        conversationId = conversationId,
                        request = SendMessageRequest(
                            content = content.trim(),
                            context = ContextPayloadDto(
                                includeMoodSummary = contextPreferences.includeMoodSummary,
                                includeAssessmentSummary = contextPreferences.includeAssessmentSummary,
                                includeStudySummary = contextPreferences.includeStudySummary
                            )
                        )
                    )
                    if (apiResponse.isSuccessful && apiResponse.body() != null) {
                        assistantContent = apiResponse.body()!!.message.content
                    }
                } catch (_: Throwable) {
                    // Network unavailable or server error -> fallback
                }

                // If API didn't return content, use MockAIGateway / SafetyEngine
                if (assistantContent.isNullOrBlank()) {
                    assistantContent = MockAIGateway.generateResponse(content.trim(), contextSummary)
                }

                val assistantMsgId = UUID.randomUUID().toString()
                val assistantMessageEntity = ChatMessageEntity(
                    id = assistantMsgId,
                    conversationId = conversationId,
                    userId = userId,
                    role = MessageRole.ASSISTANT.value,
                    content = assistantContent,
                    createdAt = System.currentTimeMillis()
                )

                chatDao.insertMessage(assistantMessageEntity)

                Result.Success(assistantMessageEntity.toDomain())
            } catch (e: Throwable) {
                Result.Error(e, "Failed to send message: ${e.message}")
            }
        }
    }

    override suspend fun deleteConversation(
        userId: String,
        conversationId: String
    ): Result<Unit> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return withContext(Dispatchers.IO) {
            try {
                chatDao.deleteConversation(conversationId, userId)
                try {
                    apiService.deleteConversation(conversationId)
                } catch (_: Throwable) {
                    // Offline delete
                }
                Result.Success(Unit)
            } catch (e: Throwable) {
                Result.Error(e, "Failed to delete conversation: ${e.message}")
            }
        }
    }
}
