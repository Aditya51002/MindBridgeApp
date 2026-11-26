package com.example.mindbridgeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_tasks",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["scheduledDate"]),
        Index(value = ["subjectId"])
    ]
)
data class StudyTaskEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val subjectId: String?,
    val title: String,
    val description: String?,
    val scheduledDate: String, // YYYY-MM-DD
    val startTime: String?, // HH:mm
    val estimatedDurationMinutes: Int,
    val priority: String, // LOW, MEDIUM, HIGH
    val status: String, // PENDING, IN_PROGRESS, COMPLETED, CANCELLED
    val createdAt: Long,
    val updatedAt: Long,
    val completedAt: Long?,
    val studyPlanId: String? = null,
    val source: String = "MANUAL"
)
