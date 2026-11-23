package com.example.mindbridgeapp.feature.auth.domain.usecase

import com.example.mindbridgeapp.feature.auth.domain.model.AuthResult
import com.example.mindbridgeapp.feature.auth.domain.model.User
import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import com.example.mindbridgeapp.feature.auth.domain.util.EmailValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        termsAccepted: Boolean
    ): Flow<AuthResult<User>> {
        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim()

        if (trimmedName.isEmpty()) {
            return flowOf(AuthResult.Error("Full name is required."))
        }
        if (trimmedEmail.isEmpty()) {
            return flowOf(AuthResult.Error("Email address is required."))
        }
        if (!EmailValidator.isValid(trimmedEmail)) {
            return flowOf(AuthResult.Error("Please enter a valid email address."))
        }
        if (password.length < 8) {
            return flowOf(AuthResult.Error("Password must be at least 8 characters."))
        }
        if (password != confirmPassword) {
            return flowOf(AuthResult.Error("Passwords do not match."))
        }
        if (!termsAccepted) {
            return flowOf(AuthResult.Error("You must accept the terms and conditions."))
        }

        return authRepository.register(trimmedName, trimmedEmail, password)
    }
}
