package com.example.mindbridgeapp.feature.auth.data.repository

import com.example.mindbridgeapp.feature.auth.data.datasource.AuthLocalDataSource
import com.example.mindbridgeapp.feature.auth.domain.model.AuthResult
import com.example.mindbridgeapp.feature.auth.domain.model.AuthSession
import com.example.mindbridgeapp.feature.auth.domain.model.User
import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class StoredUserRecord(
    val id: String,
    val fullName: String,
    val email: String,
    val passwordHash: String
)

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val localDataSource: AuthLocalDataSource,
    private val json: Json
) : AuthRepository {

    override fun observeSession(): Flow<AuthSession> = localDataSource.sessionFlow

    override suspend fun setOnboardingCompleted() {
        localDataSource.setOnboardingCompleted()
    }

    override fun login(email: String, password: String): Flow<AuthResult<User>> = flow {
        emit(AuthResult.Loading)
        val usersJson = localDataSource.registeredUsersFlow.first()
        val usersList = parseUsersList(usersJson)

        val userRecord = usersList.find { it.email.equals(email, ignoreCase = true) }

        if (userRecord == null) {
            // Default demo credentials check for quick development testing
            if (email.equals("student@calmweek.app", ignoreCase = true) && password == "Password123!") {
                val demoUser = User("demo_1", "Demo Student", "student@calmweek.app")
                localDataSource.saveActiveSession(demoUser.id, demoUser.fullName, demoUser.email, "demo_token_${UUID.randomUUID()}")
                emit(AuthResult.Success(demoUser))
                return@flow
            }
            emit(AuthResult.Error("No account found with this email address."))
            return@flow
        }

        val expectedHash = hashPassword(password)
        if (userRecord.passwordHash != expectedHash) {
            emit(AuthResult.Error("Incorrect password. Please try again."))
            return@flow
        }

        val authenticatedUser = User(userRecord.id, userRecord.fullName, userRecord.email)
        localDataSource.saveActiveSession(
            authenticatedUser.id,
            authenticatedUser.fullName,
            authenticatedUser.email,
            "local_dev_token_${UUID.randomUUID()}"
        )
        emit(AuthResult.Success(authenticatedUser))
    }

    override fun register(fullName: String, email: String, password: String): Flow<AuthResult<User>> = flow {
        emit(AuthResult.Loading)
        val usersJson = localDataSource.registeredUsersFlow.first()
        val usersList = parseUsersList(usersJson).toMutableList()

        if (usersList.any { it.email.equals(email, ignoreCase = true) } || email.equals("student@calmweek.app", ignoreCase = true)) {
            emit(AuthResult.Error("An account with this email address already exists."))
            return@flow
        }

        val newRecord = StoredUserRecord(
            id = UUID.randomUUID().toString(),
            fullName = fullName,
            email = email,
            passwordHash = hashPassword(password)
        )
        usersList.add(newRecord)

        try {
            val updatedJson = json.encodeToString(usersList)
            localDataSource.saveRegisteredUsersJson(updatedJson)

            val newUser = User(newRecord.id, newRecord.fullName, newRecord.email)
            localDataSource.saveActiveSession(
                newUser.id,
                newUser.fullName,
                newUser.email,
                "local_dev_token_${UUID.randomUUID()}"
            )
            emit(AuthResult.Success(newUser))
        } catch (e: Exception) {
            emit(AuthResult.Error("Failed to save user account locally: ${e.message}", e))
        }
    }

    override fun requestPasswordReset(email: String): Flow<AuthResult<String>> = flow {
        emit(AuthResult.Loading)
        val usersJson = localDataSource.registeredUsersFlow.first()
        val usersList = parseUsersList(usersJson)

        val exists = usersList.any { it.email.equals(email, ignoreCase = true) } || email.equals("student@calmweek.app", ignoreCase = true)
        if (exists) {
            emit(AuthResult.Success("Password reset instructions sent to $email (Demo Mode)."))
        } else {
            emit(AuthResult.Error("No registered account found with email $email."))
        }
    }

    override suspend fun logout() {
        localDataSource.clearSession()
    }

    private fun parseUsersList(jsonString: String): List<StoredUserRecord> {
        if (jsonString.isBlank()) return emptyList()
        return try {
            json.decodeFromString<List<StoredUserRecord>>(jsonString)
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun hashPassword(password: String): String {
        return password.hashCode().toString()
    }
}
