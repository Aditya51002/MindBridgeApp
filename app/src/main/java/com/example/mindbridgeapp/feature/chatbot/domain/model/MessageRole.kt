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

enum class ConversationType(val value: String) {
    WELLNESS("WELLNESS"),
    STUDY_PLANNER("STUDY_PLANNER");

    companion object {
        fun fromValue(value: String?): ConversationType {
            return entries.find { it.value.equals(value, ignoreCase = true) } ?: WELLNESS
        }
    }
}

data class Conversation(
    val id: String,
    val userId: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val lastMessagePreview: String? = null,
    val conversationType: ConversationType = ConversationType.WELLNESS
)

data class ChatContextPreferences(
    val includeMoodSummary: Boolean = false,
    val includeAssessmentSummary: Boolean = false,
    val includeStudySummary: Boolean = false
)
