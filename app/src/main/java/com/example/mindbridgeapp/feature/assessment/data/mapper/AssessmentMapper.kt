package com.example.mindbridgeapp.feature.assessment.data.mapper

import com.example.mindbridgeapp.data.local.relation.AssessmentWithAnswers
import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentResultDomain
import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentScoreCategory
import com.example.mindbridgeapp.feature.assessment.domain.recommendation.StressRecommendationEngine

fun AssessmentWithAnswers.toDomain(): AssessmentResultDomain {
    val answerMap = answers.associate { it.questionId to it.selectedScore }
    val recommendations = StressRecommendationEngine.generateRecommendations(answerMap)

    return AssessmentResultDomain(
        id = assessment.id,
        userId = assessment.userId,
        totalScore = assessment.totalScore,
        category = AssessmentScoreCategory.fromName(assessment.resultCategory),
        completedAt = assessment.completedAt,
        assessmentVersion = assessment.assessmentVersion,
        answers = answerMap,
        recommendations = recommendations
    )
}
