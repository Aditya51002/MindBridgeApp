package com.example.mindbridgeapp.feature.mood.domain.model

data class DayMoodItem(
    val dayLabel: String,
    val dateStr: String,
    val moodEntry: MoodEntryDomain?
)
