package com.example.mindbridgeapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_sessions",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["taskId"]),
        Index(value = ["startedAt"])
    ]
)
data class StudySessionEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val taskId: String?,
    val subjectId: String?,
    val title: String,
    val startedAt: Long,
    val plannedDurationMinutes: Int,
    val accumulatedPausedDurationMillis: Long,
    val lastPausedAt: Long?,
    val endedAt: Long?,
    val actualFocusDurationMillis: Long,
    val status: String, // NOT_STARTED, RUNNING, PAUSED, COMPLETED, CANCELLED
    val sessionType: String // FOCUS, SHORT_BREAK, LONG_BREAK
)
