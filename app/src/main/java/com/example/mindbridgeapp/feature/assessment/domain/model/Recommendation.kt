package com.example.mindbridgeapp.feature.assessment.domain.model

data class Recommendation(
    val id: String,
    val title: String,
    val description: String,
    val reason: String,
    val suggestedAction: String,
    val relatedCategory: QuestionCategory
)
