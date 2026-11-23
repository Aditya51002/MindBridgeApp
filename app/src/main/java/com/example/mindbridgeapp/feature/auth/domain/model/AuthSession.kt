package com.example.mindbridgeapp.feature.auth.domain.model

data class AuthSession(
    val userId: String? = null,
    val userName: String? = null,
    val email: String? = null,
    val token: String? = null,
    val isOnboardingCompleted: Boolean = false,
    val isLoggedIn: Boolean = false
)
