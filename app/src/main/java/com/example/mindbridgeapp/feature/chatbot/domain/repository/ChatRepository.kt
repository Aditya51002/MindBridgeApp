package com.example.mindbridgeapp.feature.chatbot.domain.repository

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatContextPreferences
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatMessage
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun getConversations(userId: String): Flow<List<Conversation>>
    fun getMessages(userId: String, conversationId: String): Flow<List<ChatMessage>>
    suspend fun createConversation(userId: String, initialTitle: String? = null): Result<Conversation>
    suspend fun sendMessage(
        userId: String,
        conversationId: String,
        content: String,
        contextPreferences: ChatContextPreferences
    ): Result<ChatMessage>
    suspend fun deleteConversation(userId: String, conversationId: String): Result<Unit>
}
