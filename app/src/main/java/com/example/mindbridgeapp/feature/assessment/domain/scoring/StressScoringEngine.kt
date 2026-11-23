package com.example.mindbridgeapp.feature.assessment.domain.scoring

import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentScoreCategory

object StressScoringEngine {

    fun calculateTotalScore(answers: Map<String, Int>): Int {
        if (answers.isEmpty()) return 10
        val sum = answers.values.sumOf { it.coerceIn(1, 5) }
        return sum.coerceIn(10, 50)
    }

    fun getCategoryForScore(score: Int): AssessmentScoreCategory {
        return AssessmentScoreCategory.fromScore(score)
    }
}
