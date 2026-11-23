package com.example.mindbridgeapp.feature.assessment.domain.recommendation

import com.example.mindbridgeapp.feature.assessment.domain.model.QuestionCategory
import com.example.mindbridgeapp.feature.assessment.domain.model.Recommendation

object StressRecommendationEngine {

    fun generateRecommendations(answers: Map<String, Int>): List<Recommendation> {
        val list = mutableListOf<Recommendation>()

        // 1. Academic Workload Rule
        val academicScore = answers["q_academic_workload"] ?: 3
        if (academicScore >= 4) {
            list.add(
                Recommendation(
                    id = "rec_academic_breakdown",
                    title = "Decompose Large Assignments",
                    description = "Breaking complex exam topics into 20-minute study blocks reduces cognitive overload.",
                    reason = "High reported academic workload.",
                    suggestedAction = "Try dividing today's main study topic into 3 smaller sub-tasks.",
                    relatedCategory = QuestionCategory.ACADEMIC_WORKLOAD
                )
            )
        }

        // 2. Exam Pressure Rule
        val examScore = answers["q_exam_pressure"] ?: 3
        if (examScore >= 4) {
            list.add(
                Recommendation(
                    id = "rec_exam_pacing",
                    title = "Paced Exam Preparation",
                    description = "Focus on active recall and self-testing instead of marathon cramming sessions.",
                    reason = "Frequent exam-related tension.",
                    suggestedAction = "Schedule 10-minute relaxation intervals between study sessions.",
                    relatedCategory = QuestionCategory.EXAM_PRESSURE
                )
            )
        }

        // 3. Sleep & Rest Rule
        val sleepScore = answers["q_sleep_rest"] ?: 3
        if (sleepScore >= 4) {
            list.add(
                Recommendation(
                    id = "rec_sleep_routine",
                    title = "Wind-down Wind-down Routine",
                    description = "Consistent pre-sleep wind-down time improves sleep quality and memory consolidation.",
                    reason = "Rest & recovery challenges reported.",
                    suggestedAction = "Turn off study screens 30 minutes before bedtime tonight.",
                    relatedCategory = QuestionCategory.SLEEP_REST
                )
            )
        }

        // 4. Concentration Rule
        val concentrationScore = answers["q_concentration"] ?: 3
        if (concentrationScore >= 4) {
            list.add(
                Recommendation(
                    id = "rec_focus_session",
                    title = "Short Focused Intervals",
                    description = "Using 25-minute Pomodoro focus blocks helps maintain attention span.",
                    reason = "Difficulty maintaining concentration.",
                    suggestedAction = "Use a timer for a single 25-minute distraction-free study session.",
                    relatedCategory = QuestionCategory.CONCENTRATION
                )
            )
        }

        // 5. Emotional Tension / Relaxation Rule
        val relaxationScore = answers["q_relaxation"] ?: 3
        if (relaxationScore >= 4) {
            list.add(
                Recommendation(
                    id = "rec_breathing_exercise",
                    title = "5-Minute Box Breathing",
                    description = "Deep 4-4-4-4 diaphragmatic breathing quickly reduces physiological tension.",
                    reason = "High reported difficulty relaxing.",
                    suggestedAction = "Practice 5 minutes of slow box breathing before studying.",
                    relatedCategory = QuestionCategory.RELAXATION
                )
            )
        }

        // 6. Social Support Rule
        val socialScore = answers["q_social_support"] ?: 3
        if (socialScore >= 4) {
            list.add(
                Recommendation(
                    id = "rec_peer_support",
                    title = "Connect with a Peer or Mentor",
                    description = "Sharing study concerns with classmates or mentors provides perspective and support.",
                    reason = "Limited perceived support.",
                    suggestedAction = "Reach out to a classmate or friend to discuss study progress.",
                    relatedCategory = QuestionCategory.SOCIAL_SUPPORT
                )
            )
        }

        // Fallback default recommendation if fewer than 2 match
        if (list.size < 2) {
            list.add(
                Recommendation(
                    id = "rec_general_balance",
                    title = "Daily Wellbeing Reflection",
                    description = "Consistent daily check-ins help maintain long-term academic balance.",
                    reason = "General wellness maintenance.",
                    suggestedAction = "Complete your daily mood check-in on the CalmWeek dashboard.",
                    relatedCategory = QuestionCategory.MOTIVATION
                )
            )
        }

        return list
    }
}
