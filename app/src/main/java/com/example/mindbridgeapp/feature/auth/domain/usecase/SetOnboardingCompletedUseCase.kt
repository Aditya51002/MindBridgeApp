package com.example.mindbridgeapp.feature.auth.domain.usecase

import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class SetOnboardingCompletedUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() = authRepository.setOnboardingCompleted()
}
