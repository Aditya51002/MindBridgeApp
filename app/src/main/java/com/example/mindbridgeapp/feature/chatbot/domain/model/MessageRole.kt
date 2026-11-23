package com.example.mindbridgeapp.feature.chatbot.domain.model

enum class MessageRole(val value: String) {
    USER("user"),
    ASSISTANT("assistant"),
    SYSTEM("system");

    companion object {
        fun fromValue(value: String): MessageRole {
            return entries.find { it.value.equals(value, ignoreCase = true) } ?: ASSISTANT
        }
    }
}

data class ChatMessage(
    val id: String,
    val conversationId: String,
    val userId: String,
    val role: MessageRole,
    val content: String,
    val createdAt: Long,
    val isError: Boolean = false
)

data class Conversation(
    val id: String,
    val userId: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val lastMessagePreview: String? = null
)

data class ChatContextPreferences(
    val includeMoodSummary: Boolean = false,
    val includeAssessmentSummary: Boolean = false,
    val includeStudySummary: Boolean = false
)
