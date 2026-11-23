package com.example.mindbridgeapp.feature.mood.domain.model

data class MoodEntryDomain(
    val id: String,
    val userId: String,
    val mood: MoodType,
    val intensity: Int, // 1 to 5
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val localDate: String // YYYY-MM-DD
)
