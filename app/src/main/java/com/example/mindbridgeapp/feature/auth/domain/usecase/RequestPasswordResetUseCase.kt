package com.example.mindbridgeapp.feature.auth.domain.usecase

import com.example.mindbridgeapp.feature.auth.domain.model.AuthResult
import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import com.example.mindbridgeapp.feature.auth.domain.util.EmailValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class RequestPasswordResetUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(email: String): Flow<AuthResult<String>> {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) {
            return flowOf(AuthResult.Error("Email address is required."))
        }
        if (!EmailValidator.isValid(trimmedEmail)) {
            return flowOf(AuthResult.Error("Please enter a valid email address."))
        }
        return authRepository.requestPasswordReset(trimmedEmail)
    }
}
