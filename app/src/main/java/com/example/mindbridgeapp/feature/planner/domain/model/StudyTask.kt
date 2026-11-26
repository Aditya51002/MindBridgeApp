package com.example.mindbridgeapp.feature.planner.domain.model

data class StudyTask(
    val id: String,
    val userId: String,
    val subjectId: String? = null,
    val subjectName: String? = null,
    val subjectColorKey: String? = null,
    val title: String,
    val description: String? = null,
    val scheduledDate: String, // YYYY-MM-DD
    val startTime: String? = null, // HH:mm
    val estimatedDurationMinutes: Int = 30,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val status: TaskStatus = TaskStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val studyPlanId: String? = null,
    val source: String = "MANUAL"
)
