package com.example.mindbridgeapp.feature.chatbot.data.mapper

import com.example.mindbridgeapp.data.local.entity.ChatMessageEntity
import com.example.mindbridgeapp.data.local.entity.ConversationEntity
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatMessage
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import com.example.mindbridgeapp.feature.chatbot.domain.model.MessageRole

fun ConversationEntity.toDomain(lastPreview: String? = null): Conversation = Conversation(
    id = id,
    userId = userId,
    title = title,
    createdAt = createdAt,
    updatedAt = updatedAt,
    lastMessagePreview = lastPreview
)

fun Conversation.toEntity(): ConversationEntity = ConversationEntity(
    id = id,
    userId = userId,
    title = title,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ChatMessageEntity.toDomain(): ChatMessage = ChatMessage(
    id = id,
    conversationId = conversationId,
    userId = userId,
    role = MessageRole.fromValue(role),
    content = content,
    createdAt = createdAt,
    isError = isError
)

fun ChatMessage.toEntity(): ChatMessageEntity = ChatMessageEntity(
    id = id,
    conversationId = conversationId,
    userId = userId,
    role = role.value,
    content = content,
    createdAt = createdAt,
    isError = isError
)
