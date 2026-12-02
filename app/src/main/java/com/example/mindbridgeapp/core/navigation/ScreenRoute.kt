package com.example.mindbridgeapp.core.navigation

sealed class ScreenRoute(val route: String, val title: String) {
    data object Splash : ScreenRoute("splash", "Splash")
    data object Onboarding : ScreenRoute("onboarding", "Welcome to CalmWeek")
    data object Login : ScreenRoute("login", "Sign In")
    data object Register : ScreenRoute("register", "Create Account")
    data object ForgotPassword : ScreenRoute("forgot_password", "Reset Password")
    data object Home : ScreenRoute("home", "CalmWeek Home")
    data object MoodHistory : ScreenRoute("mood_history", "Mood History")
    data object AssessmentIntro : ScreenRoute("assessment_intro", "Stress Assessment")
    data object AssessmentQuestionnaire : ScreenRoute("assessment_questionnaire", "Questionnaire")
    data object AssessmentReview : ScreenRoute("assessment_review", "Review Answers")
    data object AssessmentResult : ScreenRoute("assessment_result", "Assessment Result") {
        fun createRoute(assessmentId: String): String = "assessment_result?assessmentId=$assessmentId"
    }
    data object AssessmentHistory : ScreenRoute("assessment_history", "Assessment History")
    data object LearningProfile : ScreenRoute("learning_profile", "Learning Profile")
    data object PlannerDashboard : ScreenRoute("planner_dashboard", "Smart Study Planner")
    data object StudySession : ScreenRoute("study_session", "Study Session") {
        fun createRoute(taskId: String? = null, taskTitle: String? = null): String {
            val tId = taskId.orEmpty()
            val tTitle = taskTitle.orEmpty()
            return "study_session?taskId=$tId&taskTitle=$tTitle"
        }
    }
    data object StudyHistory : ScreenRoute("study_history", "Study History")
    data object Insights : ScreenRoute("insights", "Wellness Insights")
    data object AISupport : ScreenRoute("ai_support", "AI Companion")
    data object AIStudyPlanner : ScreenRoute("ai_study_planner", "AI Study Planner")
    data object CalmCorner : ScreenRoute("calm_corner", "Calm Corner")
    data object ExamJournal : ScreenRoute("exam_journal", "Exam Stress Journal")
    data object Notifications : ScreenRoute("notifications", "Notifications")
    data object Profile : ScreenRoute("profile", "Profile & Settings")
}
