package com.example.mindbridgeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pending_sync_outbox",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["status"]),
        Index(value = ["entityType", "entityId"])
    ]
)
data class PendingSyncEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val entityType: String, // MOOD, ASSESSMENT, SUBJECT, STUDY_TASK, STUDY_SESSION, STUDY_PLAN, JOURNAL, CONVERSATION, CHAT_MESSAGE
    val entityId: String,
    val operation: String, // CREATE, UPDATE, DELETE
    val payloadJson: String,
    val clientUpdatedAt: Long,
    val status: String = "PENDING", // PENDING, SYNC_FAILED, SYNCED
    val retryCount: Int = 0,
    val lastError: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
