package com.example.mindbridgeapp.domain.model

data class StudentWellnessStatus(
    val appName: String = "CalmWeek",
    val tagline: String = "Empowering Students through Calm, Balance & Stress Management",
    val currentPhase: String = "Phase 0: Project Foundation",
    val statusMessage: String = "Foundation established with Clean Architecture, Hilt DI, Navigation Compose, Room, Retrofit & DataStore.",
    val modulesReady: List<String> = listOf(
        "Onboarding & Auth",
        "Mood Tracking",
        "Stress Assessment",
        "Study Planner",
        "AI Support",
        "Relaxation Hub",
        "Insights & Analytics",
        "Profile"
    )
)
