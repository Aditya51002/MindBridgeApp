package com.example.mindbridgeapp.feature.planner.domain.model

data class StudySession(
    val id: String,
    val userId: String,
    val taskId: String? = null,
    val subjectId: String? = null,
    val title: String,
    val startedAt: Long,
    val plannedDurationMinutes: Int = 25,
    val accumulatedPausedDurationMillis: Long = 0L,
    val lastPausedAt: Long? = null,
    val endedAt: Long? = null,
    val actualFocusDurationMillis: Long = 0L,
    val status: SessionStatus = SessionStatus.NOT_STARTED,
    val sessionType: SessionType = SessionType.FOCUS
)
