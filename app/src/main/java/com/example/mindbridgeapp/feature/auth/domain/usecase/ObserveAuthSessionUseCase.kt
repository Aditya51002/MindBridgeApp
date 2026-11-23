package com.example.mindbridgeapp.feature.auth.domain.usecase

import com.example.mindbridgeapp.feature.auth.domain.model.AuthSession
import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAuthSessionUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<AuthSession> = authRepository.observeSession()
}
