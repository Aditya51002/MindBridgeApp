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

        if (trimmedName.length !in 2..100) {
            return flowOf(AuthResult.Error("Full name must be between 2 and 100 characters."))
        }
        if (trimmedEmail.isEmpty()) {
            return flowOf(AuthResult.Error("Email address is required."))
        }
        if (!EmailValidator.isValid(trimmedEmail)) {
            return flowOf(AuthResult.Error("Please enter a valid email address."))
        }
        if (password.length !in 8..128) {
            return flowOf(AuthResult.Error("Password must be between 8 and 128 characters."))
        }
        if (password.none { it in 'A'..'Z' } || password.none { it in 'a'..'z' } || password.none { it in '0'..'9' }) {
            return flowOf(AuthResult.Error("Password must include an uppercase letter, a lowercase letter, and a number."))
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
