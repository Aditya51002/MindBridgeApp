package com.example.mindbridgeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "chat_conversations",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["updatedAt"]),
        Index(value = ["userId", "conversationType"])
    ]
)
data class ConversationEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val conversationType: String = "WELLNESS"
)
