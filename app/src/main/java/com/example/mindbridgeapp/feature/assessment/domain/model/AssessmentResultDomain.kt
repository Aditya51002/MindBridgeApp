package com.example.mindbridgeapp.feature.assessment.domain.model

data class AssessmentResultDomain(
    val id: String,
    val userId: String,
    val totalScore: Int,
    val maxScore: Int = 50,
    val category: AssessmentScoreCategory,
    val completedAt: Long,
    val assessmentVersion: String = "1.0",
    val answers: Map<String, Int>, // questionId -> selectedScore (1..5)
    val recommendations: List<Recommendation> = emptyList()
)
