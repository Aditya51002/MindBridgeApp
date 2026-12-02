package com.example.mindbridgeapp.feature.auth.domain.repository

import com.example.mindbridgeapp.feature.auth.domain.model.AuthResult
import com.example.mindbridgeapp.feature.auth.domain.model.AuthSession
import com.example.mindbridgeapp.feature.auth.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeSession(): Flow<AuthSession>
    suspend fun setOnboardingCompleted()
    fun login(email: String, password: String): Flow<AuthResult<User>>
    fun register(fullName: String, email: String, password: String): Flow<AuthResult<User>>
    fun requestPasswordReset(email: String): Flow<AuthResult<String>>
    suspend fun logout()
    suspend fun saveCredentials(userId: String, fullName: String, email: String, password: String) {}
    suspend fun getSavedEmail(): String? = null
    suspend fun clearSavedCredentials() {}
}
