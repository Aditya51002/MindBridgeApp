package com.example.mindbridgeapp.feature.chatbot.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class CreateConversationRequest(
    val title: String? = null,
    val type: String = "WELLNESS"
)

@Serializable
data class ConversationDto(
    val id: String,
    val userId: String,
    val title: String,
    val createdAt: String,
    val updatedAt: String,
    val type: String? = null
)

@Serializable
data class SendMessageRequest(
    val content: String,
    val context: ContextPayloadDto? = null
)

@Serializable
data class ContextPayloadDto(
    val includeMoodSummary: Boolean = false,
    val includeAssessmentSummary: Boolean = false,
    val includeStudySummary: Boolean = false
)

@Serializable
data class ChatMessageDto(
    val id: String,
    val conversationId: String,
    val userId: String,
    val role: String,
    val content: String,
    val createdAt: String
)

@Serializable
data class SendMessageResponse(
    val conversationId: String,
    val message: ChatMessageDto
)
