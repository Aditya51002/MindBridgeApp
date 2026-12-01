package com.example.mindbridgeapp.feature.chatbot.data.remote

import java.util.UUID

object MockStudyPlanGenerator {
    fun generateMockPlan(request: GeneratePlanRequest): GeneratePlanResponse {
        val planId = UUID.randomUUID().toString()
        val subject1Id = request.existingSubjects.firstOrNull()?.id ?: "subj_general_1"
        val subject1Name = request.existingSubjects.firstOrNull()?.name ?: "General Review"
        val subject2Id = request.existingSubjects.getOrNull(1)?.id ?: "subj_general_2"
        val subject2Name = request.existingSubjects.getOrNull(1)?.name ?: "Practice Questions"

        return GeneratePlanResponse(
            planId = planId,
            title = "Personalized Exam Preparation Plan",
            summary = "A proposed timetable tailored to your upcoming examinations and available study hours.",
            status = "DRAFT",
            sessions = listOf(
                ProposedSessionDto(
                    temporaryId = UUID.randomUUID().toString(),
                    subjectId = subject1Id,
                    title = "$subject1Name Concept Revision",
                    description = "Revise core concepts and chapters.",
                    date = "2026-11-24",
                    startTime = "09:00",
                    endTime = "10:30",
                    durationMinutes = 90,
                    sessionType = "FOCUS",
                    priority = "HIGH"
                ),
                ProposedSessionDto(
                    temporaryId = UUID.randomUUID().toString(),
                    subjectId = subject2Id,
                    title = "$subject2Name Practice",
                    description = "Practice important exam questions.",
                    date = "2026-11-24",
                    startTime = "10:45",
                    endTime = "11:45",
                    durationMinutes = 60,
                    sessionType = "FOCUS",
                    priority = "MEDIUM"
                )
            )
        )
    }
}
