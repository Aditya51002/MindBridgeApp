package com.example.mindbridgeapp.feature.assessment.domain.model

import androidx.compose.ui.graphics.Color
import com.example.mindbridgeapp.core.designsystem.color.ColorTokens

enum class AssessmentScoreCategory(
    val label: String,
    val scoreRangeText: String,
    val minScore: Int,
    val maxScore: Int,
    val color: Color,
    val summaryText: String
) {
    LOWER_STRESS(
        label = "Lower Reported Stress",
        scoreRangeText = "10–19",
        minScore = 10,
        maxScore = 19,
        color = ColorTokens.StressLow,
        summaryText = "Your answers indicate a lower level of reported exam and academic stress."
    ),
    MILD_STRESS(
        label = "Mild Reported Stress",
        scoreRangeText = "20–29",
        minScore = 20,
        maxScore = 29,
        color = ColorTokens.StressModerate,
        summaryText = "You are experiencing mild academic pressure. Light adjustments can help maintain balance."
    ),
    ELEVATED_STRESS(
        label = "Elevated Reported Stress",
        scoreRangeText = "30–39",
        minScore = 30,
        maxScore = 39,
        color = ColorTokens.StressElevated,
        summaryText = "Your responses reflect elevated stress levels. Incorporating rest and structured study breaks is recommended."
    ),
    HIGHER_STRESS(
        label = "Higher Reported Stress",
        scoreRangeText = "40–50",
        minScore = 40,
        maxScore = 50,
        color = ColorTokens.StressHigh,
        summaryText = "Your answers indicate significant reported stress. Prioritize self-care, rest, and seeking support."
    );

    companion object {
        fun fromScore(score: Int): AssessmentScoreCategory {
            val clamped = score.coerceIn(10, 50)
            return entries.find { clamped in it.minScore..it.maxScore } ?: MILD_STRESS
        }

        fun fromName(name: String?): AssessmentScoreCategory {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: MILD_STRESS
        }
    }
}
