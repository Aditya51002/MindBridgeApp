package com.example.mindbridgeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mood_entries",
    indices = [
        Index(value = ["userId", "localDate"], unique = true)
    ]
)
data class MoodEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val mood: String, // VERY_HAPPY, HAPPY, NEUTRAL, LOW, VERY_LOW
    val intensity: Int, // 1 to 5
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val localDate: String // YYYY-MM-DD
)
