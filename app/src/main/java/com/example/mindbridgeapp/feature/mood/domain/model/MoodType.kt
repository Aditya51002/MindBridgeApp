package com.example.mindbridgeapp.feature.mood.domain.model

enum class MoodType(
    val emoji: String,
    val label: String,
    val description: String
) {
    VERY_HAPPY("🤩", "Very Happy", "Feeling joyful and energetic"),
    HAPPY("🙂", "Happy", "Feeling positive and peaceful"),
    NEUTRAL("😐", "Neutral", "Feeling okay or balanced"),
    LOW("🙁", "Low", "Feeling a bit down or stressed"),
    VERY_LOW("😫", "Very Low", "Feeling overwhelmed or exhausted");

    companion object {
        fun fromName(name: String?): MoodType {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: NEUTRAL
        }
    }
}
