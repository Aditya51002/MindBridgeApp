package com.example.mindbridgeapp.feature.assessment.domain.model

enum class QuestionCategory(val label: String) {
    ACADEMIC_WORKLOAD("Academic Workload"),
    EXAM_PRESSURE("Exam Pressure"),
    SLEEP_REST("Sleep & Rest"),
    CONCENTRATION("Concentration"),
    EMOTIONAL_TENSION("Emotional Tension"),
    TIME_MANAGEMENT("Time Management"),
    MOTIVATION("Motivation & Focus"),
    SOCIAL_SUPPORT("Social Support"),
    FATIGUE("Physical & Mental Fatigue"),
    RELAXATION("Ability to Relax")
}

data class AnswerOption(
    val score: Int, // 1 to 5
    val label: String
)

val defaultAnswerOptions = listOf(
    AnswerOption(1, "Never"),
    AnswerOption(2, "Rarely"),
    AnswerOption(3, "Sometimes"),
    AnswerOption(4, "Often"),
    AnswerOption(5, "Almost Always")
)

data class Question(
    val id: String,
    val number: Int,
    val category: QuestionCategory,
    val text: String,
    val options: List<AnswerOption> = defaultAnswerOptions
)
