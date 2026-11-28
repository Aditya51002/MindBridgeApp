package com.example.mindbridgeapp.feature.chatbot.data.remote

import com.example.mindbridgeapp.feature.chatbot.domain.safety.AISafetyEngine
import java.util.UUID
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object MockAIGateway {

    fun generateResponse(userMessage: String, contextSummary: String? = null): String {
        if (AISafetyEngine.isCrisisMessage(userMessage)) {
            return AISafetyEngine.getCrisisResponse()
        }

        val lower = userMessage.lowercase()
        val contextPrefix = if (!contextSummary.isNullOrBlank()) "[$contextSummary]\n\n" else ""

        if (lower.contains("plan") || lower.contains("timetable") || lower.contains("schedule")) {
            val req = GeneratePlanRequest(
                studentRequirements = userMessage,
                existingSubjects = emptyList(),
                availabilityContext = "5 hours daily"
            )
            val plan = MockStudyPlanGenerator.generateMockPlan(req)
            return Json.encodeToString(plan)
        }

        val body = when {
            lower.contains("stressed") || lower.contains("exam") || lower.contains("anxious") -> {
                "Exam pressure can feel heavy, especially when deadlines stack up. A great first step is to pick one topic and focus on a single 25-minute study block. Would you like help breaking down your study plan into smaller steps?"
            }
            lower.contains("routine") || lower.contains("organize") -> {
                "Building a balanced study routine is all about consistency and adequate rest. Try scheduling 2-3 focused study blocks each day with 5-minute stretch breaks in between. How many hours are you aiming to study today?"
            }
            lower.contains("relaxation") || lower.contains("relax") || lower.contains("breathing") -> {
                "Here is a quick 2-minute box breathing technique: Inhale deeply for 4 seconds, hold for 4 seconds, exhale slowly for 4 seconds, and pause for 4 seconds. Repeat 3 times whenever you feel tense."
            }
            lower.contains("motivat") || lower.contains("procrastinat") || lower.contains("tired") -> {
                "It's completely normal to experience low motivation during long exam weeks. Instead of forcing a 3-hour marathon session, commit to just 5 minutes of light reading. Action often creates motivation!"
            }
            lower.contains("mood") || lower.contains("week") || lower.contains("reflect") -> {
                "Taking time to reflect on your week helps build self-awareness. Notice which days felt most productive and what restored your energy. What was one positive moment from your day so far?"
            }
            else -> {
                "I'm here to listen and help you navigate study stress and balance. How are you feeling about your workload today, and what's the main task on your mind?"
            }
        }

        return "$contextPrefix$body"
    }
}
