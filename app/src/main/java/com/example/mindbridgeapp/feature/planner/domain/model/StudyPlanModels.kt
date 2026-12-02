package com.example.mindbridgeapp.feature.planner.domain.model

import kotlinx.serialization.Serializable

enum class StudyPlanStatus {
    DRAFT, ACCEPTED, ACTIVE, COMPLETED, ARCHIVED, REJECTED;

    companion object {
        fun fromName(name: String?): StudyPlanStatus {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: DRAFT
        }
    }
}

enum class StudyPlanSource {
    AI_GENERATED, MANUAL;

    companion object {
        fun fromName(name: String?): StudyPlanSource {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: MANUAL
        }
    }
}

data class StudyPlan(
    val id: String,
    val userId: String,
    val title: String,
    val description: String?,
    val status: StudyPlanStatus,
    val source: StudyPlanSource,
    val generationId: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val acceptedAt: Long?,
    val timezone: String
)

@Serializable
data class ProposedStudySession(
    val temporaryId: String,
    val subjectId: String,
    val title: String,
    val description: String,
    val date: String, // YYYY-MM-DD
    val startTime: String, // HH:mm
    val endTime: String, // HH:mm
    val durationMinutes: Int,
    val sessionType: String,
    val priority: TaskPriority
)

@Serializable
data class GeneratedStudyPlan(
    val planId: String,
    val title: String,
    val summary: String,
    val status: String,
    val sessions: List<ProposedStudySession>,
    val subject: String? = null,
    val units: String? = null,
    val examDate: String? = null,
    val explanation: String? = null
)
