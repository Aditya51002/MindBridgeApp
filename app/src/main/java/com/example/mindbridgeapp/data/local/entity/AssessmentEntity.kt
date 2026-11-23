package com.example.mindbridgeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "assessment_records",
    indices = [
        Index(value = ["userId", "completedAt"])
    ]
)
data class AssessmentEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val totalScore: Int,
    val resultCategory: String, // LOWER_STRESS, MILD_STRESS, ELEVATED_STRESS, HIGHER_STRESS
    val assessmentVersion: String = "1.0",
    val completedAt: Long,
    val createdAt: Long
)
