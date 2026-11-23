package com.example.mindbridgeapp.feature.chatbot.domain.context

import com.example.mindbridgeapp.data.local.dao.AssessmentDao
import com.example.mindbridgeapp.data.local.dao.MoodDao
import com.example.mindbridgeapp.data.local.dao.PlannerDao
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatContextPreferences
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatContextBuilder @Inject constructor(
    private val moodDao: MoodDao,
    private val assessmentDao: AssessmentDao,
    private val plannerDao: PlannerDao
) {

    suspend fun buildContextSummary(
        userId: String,
        preferences: ChatContextPreferences,
        todayLocalDate: String
    ): String? {
        if (!preferences.includeMoodSummary &&
            !preferences.includeAssessmentSummary &&
            !preferences.includeStudySummary
        ) {
            return null
        }

        val parts = mutableListOf<String>()

        if (preferences.includeMoodSummary) {
            val todayMood = moodDao.getMoodForDate(userId, todayLocalDate).first()
            if (todayMood != null) {
                parts.add("Today's Mood: ${todayMood.mood} (Intensity: ${todayMood.intensity}/5)")
            }
        }

        if (preferences.includeAssessmentSummary) {
            val latestAssessment = assessmentDao.getLatestAssessmentForUser(userId).first()
            if (latestAssessment != null) {
                parts.add("Latest Stress Assessment: ${latestAssessment.assessment.resultCategory} (Score: ${latestAssessment.assessment.totalScore}/50)")
            }
        }

        if (preferences.includeStudySummary) {
            val todayTasks = plannerDao.getTasksForDate(userId, todayLocalDate).first()
            if (todayTasks.isNotEmpty()) {
                val completed = todayTasks.count { it.status == "COMPLETED" }
                parts.add("Study Schedule: $completed/${todayTasks.size} tasks completed today")
            }
        }

        return if (parts.isNotEmpty()) "User Wellness Context: ${parts.joinToString("; ")}" else null
    }
}
