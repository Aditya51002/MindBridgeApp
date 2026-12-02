package com.example.mindbridgeapp

import com.example.mindbridgeapp.feature.auth.domain.model.AuthResult
import com.example.mindbridgeapp.feature.auth.domain.model.AuthSession
import com.example.mindbridgeapp.feature.auth.domain.model.User
import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import com.example.mindbridgeapp.feature.auth.domain.usecase.LoginUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.RegisterUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeAuthRepository : AuthRepository {
    private var session = AuthSession()

    override fun observeSession(): Flow<AuthSession> = flowOf(session)

    override suspend fun setOnboardingCompleted() {
        session = session.copy(isOnboardingCompleted = true)
    }

    override fun login(email: String, password: String): Flow<AuthResult<User>> {
        return if (email == "student@calmweek.app" && password == "Password123!") {
            session = session.copy(isLoggedIn = true, userId = "1", email = email)
            flowOf(AuthResult.Success(User("1", "Demo Student", email)))
        } else {
            flowOf(AuthResult.Error("Invalid credentials"))
        }
    }

    override fun register(fullName: String, email: String, password: String): Flow<AuthResult<User>> {
        session = session.copy(isLoggedIn = true, userId = "2", userName = fullName, email = email)
        return flowOf(AuthResult.Success(User("2", fullName, email)))
    }

    override fun requestPasswordReset(email: String): Flow<AuthResult<String>> {
        return flowOf(AuthResult.Success("Reset link sent"))
    }

    override suspend fun logout() {
        session = session.copy(isLoggedIn = false, token = null)
    }
}

class AuthValidationTest {

    private val fakeRepository = FakeAuthRepository()
    private val loginUseCase = LoginUseCase(fakeRepository)
    private val registerUseCase = RegisterUseCase(fakeRepository)

    @Test
    fun login_withEmptyEmail_returnsError() = runTest {
        val result = loginUseCase("", "Password123!").first()
        assertTrue(result is AuthResult.Error)
        assertEquals("Email address is required.", (result as AuthResult.Error).message)
    }

    @Test
    fun register_withShortPassword_returnsError() = runTest {
        val result = registerUseCase("Alex Student", "alex@example.com", "short", "short", true).first()
        assertTrue(result is AuthResult.Error)
        assertEquals("Password must be between 8 and 128 characters.", (result as AuthResult.Error).message)
    }

    @Test
    fun register_withMismatchedPassword_returnsError() = runTest {
        val result = registerUseCase("Alex Student", "alex@example.com", "Password123!", "Password456!", true).first()
        assertTrue(result is AuthResult.Error)
        assertEquals("Passwords do not match.", (result as AuthResult.Error).message)
    }

    @Test
    fun register_withoutAcceptingTerms_returnsError() = runTest {
        val result = registerUseCase("Alex Student", "alex@example.com", "Password123!", "Password123!", false).first()
        assertTrue(result is AuthResult.Error)
        assertEquals("You must accept the terms and conditions.", (result as AuthResult.Error).message)
    }

    @Test
    fun login_withValidDemoCredentials_returnsSuccess() = runTest {
        val result = loginUseCase("student@calmweek.app", "Password123!").first()
        assertTrue(result is AuthResult.Success)
        assertEquals("Demo Student", (result as AuthResult.Success).data.fullName)
    }
}
