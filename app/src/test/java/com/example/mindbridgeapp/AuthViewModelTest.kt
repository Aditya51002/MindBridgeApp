package com.example.mindbridgeapp

import com.example.mindbridgeapp.feature.auth.domain.usecase.LoginUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.LogoutUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.RegisterUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.RequestPasswordResetUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.SetOnboardingCompletedUseCase
import com.example.mindbridgeapp.feature.auth.presentation.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeRepository: FakeAuthRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeAuthRepository()
        viewModel = AuthViewModel(
            ObserveAuthSessionUseCase(fakeRepository),
            SetOnboardingCompletedUseCase(fakeRepository),
            LoginUseCase(fakeRepository),
            RegisterUseCase(fakeRepository),
            RequestPasswordResetUseCase(fakeRepository),
            LogoutUseCase(fakeRepository),
            fakeRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun login_withValidCredentials_triggersSuccessCallback() = runTest {
        var successCalled = false
        viewModel.login("student@calmweek.app", "Password123!") {
            successCalled = true
        }

        assertTrue(successCalled)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun login_withInvalidCredentials_setsErrorMessage() = runTest {
        var successCalled = false
        viewModel.login("unknown@calmweek.app", "WrongPass123!") {
            successCalled = true
        }

        assertTrue(!successCalled)
        assertEquals("Invalid credentials", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun register_withValidData_triggersSuccessCallback() = runTest {
        var successCalled = false
        viewModel.register("Alex Student", "alex@example.com", "Password123!", "Password123!", true) {
            successCalled = true
        }

        assertTrue(successCalled)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun requestPasswordReset_withValidEmail_setsSuccessMessage() = runTest {
        viewModel.requestPasswordReset("student@calmweek.app")
        assertNotNull(viewModel.uiState.value.successMessage)
    }

    @Test
    fun login_withPromptToSave_showsPromptAndCompletesOnDismiss() = runTest {
        var successCalled = false
        viewModel.login("student@calmweek.app", "Password123!", promptToSaveCredentials = true) {
            successCalled = true
        }

        assertTrue(viewModel.uiState.value.showSaveCredentialsPrompt)
        assertFalse(successCalled)

        viewModel.dismissSaveCredentialsPrompt()
        assertFalse(viewModel.uiState.value.showSaveCredentialsPrompt)
        assertTrue(successCalled)
        assertFalse(viewModel.uiState.value.hasSavedCredentials)
    }

    @Test
    fun confirmAndForgetSavedCredentials_updatesState() = runTest {
        var successCalled = false
        viewModel.login("student@calmweek.app", "Password123!", promptToSaveCredentials = true) {
            successCalled = true
        }
        viewModel.confirmSaveCredentials()

        assertTrue(successCalled)
        assertTrue(viewModel.uiState.value.hasSavedCredentials)
        assertEquals("student@calmweek.app", viewModel.uiState.value.savedEmail)

        viewModel.forgetSavedCredentials()
        assertFalse(viewModel.uiState.value.hasSavedCredentials)
        assertNull(viewModel.uiState.value.savedEmail)
    }

    private fun assertNotNull(value: Any?) {
        assertTrue(value != null)
    }
}
