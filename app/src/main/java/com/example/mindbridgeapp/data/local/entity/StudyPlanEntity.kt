package com.example.mindbridgeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_plans",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["status"])
    ]
)
data class StudyPlanEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val title: String,
    val description: String?,
    val status: String, // DRAFT, ACCEPTED, ACTIVE, COMPLETED, ARCHIVED, REJECTED
    val source: String, // AI_GENERATED, MANUAL
    val generationId: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val acceptedAt: Long?,
    val timezone: String
)
