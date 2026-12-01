package com.example.mindbridgeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "journal_entries",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["date"])
    ]
)
data class JournalEntryEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val date: String, // YYYY-MM-DD
    val prompt: String,
    val content: String,
    val mood: String?, // MoodType.name or null
    val createdAt: Long,
    val updatedAt: Long,
    val isDeleted: Boolean = false
)
