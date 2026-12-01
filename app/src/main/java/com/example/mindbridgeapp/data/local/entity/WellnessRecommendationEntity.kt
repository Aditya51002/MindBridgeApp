package com.example.mindbridgeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "wellness_recommendations",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["status"]),
        Index(value = ["ruleId", "relatedPeriodStart", "relatedPeriodEnd"])
    ]
)
data class WellnessRecommendationEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val ruleId: String,
    val title: String,
    val description: String,
    val reason: String?,
    val suggestedAction: String?,
    val category: String,
    val priority: String,
    val relatedPeriodStart: Long,
    val relatedPeriodEnd: Long,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
    val completedAt: Long?,
    val dismissedAt: Long?
)
