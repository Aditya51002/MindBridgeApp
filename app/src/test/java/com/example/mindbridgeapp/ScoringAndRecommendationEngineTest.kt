package com.example.mindbridgeapp

import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentScoreCategory
import com.example.mindbridgeapp.feature.assessment.domain.model.QuestionCategory
import com.example.mindbridgeapp.feature.assessment.domain.recommendation.StressRecommendationEngine
import com.example.mindbridgeapp.feature.assessment.domain.scoring.StressScoringEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoringAndRecommendationEngineTest {

    @Test
    fun scoringEngine_minimumScore_mapsToLowerStress() {
        val answers = mapOf(
            "q1" to 1, "q2" to 1, "q3" to 1, "q4" to 1, "q5" to 1,
            "q6" to 1, "q7" to 1, "q8" to 1, "q9" to 1, "q10" to 1
        )
        val score = StressScoringEngine.calculateTotalScore(answers)
        val category = StressScoringEngine.getCategoryForScore(score)

        assertEquals(10, score)
        assertEquals(AssessmentScoreCategory.LOWER_STRESS, category)
    }

    @Test
    fun scoringEngine_scoreTwenty_mapsToMildStress() {
        val score = 20
        val category = StressScoringEngine.getCategoryForScore(score)
        assertEquals(AssessmentScoreCategory.MILD_STRESS, category)
    }

    @Test
    fun scoringEngine_scoreThirty_mapsToElevatedStress() {
        val score = 30
        val category = StressScoringEngine.getCategoryForScore(score)
        assertEquals(AssessmentScoreCategory.ELEVATED_STRESS, category)
    }

    @Test
    fun scoringEngine_maximumScore_mapsToHigherStress() {
        val answers = mapOf(
            "q1" to 5, "q2" to 5, "q3" to 5, "q4" to 5, "q5" to 5,
            "q6" to 5, "q7" to 5, "q8" to 5, "q9" to 5, "q10" to 5
        )
        val score = StressScoringEngine.calculateTotalScore(answers)
        val category = StressScoringEngine.getCategoryForScore(score)

        assertEquals(50, score)
        assertEquals(AssessmentScoreCategory.HIGHER_STRESS, category)
    }

    @Test
    fun recommendationEngine_highAcademicWorkload_generatesWorkloadRecommendation() {
        val answers = mapOf("q_academic_workload" to 5, "q_sleep_rest" to 4)
        val recommendations = StressRecommendationEngine.generateRecommendations(answers)

        assertTrue(recommendations.any { it.relatedCategory == QuestionCategory.ACADEMIC_WORKLOAD })
        assertTrue(recommendations.any { it.relatedCategory == QuestionCategory.SLEEP_REST })
    }
}
