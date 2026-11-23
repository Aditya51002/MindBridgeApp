package com.example.mindbridgeapp.feature.auth.domain.usecase

import com.example.mindbridgeapp.feature.auth.domain.model.AuthResult
import com.example.mindbridgeapp.feature.auth.domain.model.User
import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import com.example.mindbridgeapp.feature.auth.domain.util.EmailValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(email: String, password: String): Flow<AuthResult<User>> {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) {
            return flowOf(AuthResult.Error("Email address is required."))
        }
        if (!EmailValidator.isValid(trimmedEmail)) {
            return flowOf(AuthResult.Error("Please enter a valid email address."))
        }
        if (password.isEmpty()) {
            return flowOf(AuthResult.Error("Password is required."))
        }
        return authRepository.login(trimmedEmail, password)
    }
}
