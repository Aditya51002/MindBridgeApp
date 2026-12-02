package com.example.mindbridgeapp.feature.learningprofile.data.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
data class LearningAssessmentDefinitionDto(
    val version: String,
    val estimatedMinutes: Int,
    val questions: List<LearningQuestionDto>
)

@Serializable
data class LearningQuestionDto(
    val id: String,
    val category: String,
    val text: String,
    val type: String,
    val choices: List<LearningChoiceDto>,
    val exclusiveChoices: List<String> = emptyList(),
    val allowOther: Boolean = false
)

@Serializable
data class LearningChoiceDto(
    val value: String,
    val label: String
)

@Serializable
data class LearningAnswerDto(
    val selected: JsonElement,
    val otherText: String? = null
)

@Serializable
data class LearningProfileDto(
    val status: String,
    val completionPercentage: Int,
    val assessmentVersion: String? = null,
    val profileVersion: Int? = null,
    val answers: Map<String, LearningAnswerDto> = emptyMap(),
    val baseline: JsonObject? = null,
    val currentPreferences: JsonObject? = null,
    val derivedPreferences: JsonObject? = null,
    val updatedAt: String? = null,
    val completedAt: String? = null
)

@Serializable
data class LearningProfileSnapshotDto(
    val profileVersion: Int,
    val assessmentVersion: String,
    val answers: Map<String, LearningAnswerDto>,
    val profileData: JsonObject,
    val source: String,
    val createdAt: String
)

@Serializable
data class LearningAnswersRequest(
    val answers: Map<String, LearningAnswerDto>
)
