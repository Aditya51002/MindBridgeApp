package com.example.mindbridgeapp.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.feature.auth.domain.model.AuthResult
import com.example.mindbridgeapp.feature.auth.domain.model.AuthSession
import com.example.mindbridgeapp.feature.auth.domain.model.User
import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import com.example.mindbridgeapp.feature.auth.domain.usecase.LoginUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.LogoutUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.RegisterUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.RequestPasswordResetUseCase
import com.example.mindbridgeapp.feature.auth.domain.usecase.SetOnboardingCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val savedEmail: String? = null,
    val hasSavedCredentials: Boolean = false,
    val showSaveCredentialsPrompt: Boolean = false
)

private data class PendingCredentialSave(
    val user: User,
    val password: String,
    val onComplete: () -> Unit
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val setOnboardingCompletedUseCase: SetOnboardingCompletedUseCase,
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val requestPasswordResetUseCase: RequestPasswordResetUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    val sessionState: StateFlow<AuthSession> = observeAuthSessionUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AuthSession()
        )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var pendingCredentialSave: PendingCredentialSave? = null

    init {
        viewModelScope.launch {
            val savedEmail = authRepository.getSavedEmail()
            _uiState.value = _uiState.value.copy(
                savedEmail = savedEmail,
                hasSavedCredentials = !savedEmail.isNullOrBlank()
            )
        }
    }

    fun completeOnboarding(onSuccess: () -> Unit) {
        viewModelScope.launch {
            setOnboardingCompletedUseCase()
            onSuccess()
        }
    }

    fun login(
        email: String,
        password: String,
        promptToSaveCredentials: Boolean = false,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            loginUseCase(email, password).collect { result ->
                when (result) {
                    is AuthResult.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
                    }
                    is AuthResult.Success -> {
                        val alreadySavedForUser = _uiState.value.savedEmail
                            ?.equals(result.data.email, ignoreCase = true) == true
                        if (promptToSaveCredentials && !alreadySavedForUser) {
                            pendingCredentialSave = PendingCredentialSave(result.data, password, onSuccess)
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                errorMessage = null,
                                showSaveCredentialsPrompt = true
                            )
                        } else {
                            _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = null)
                            onSuccess()
                        }
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun confirmSaveCredentials() {
        val pending = pendingCredentialSave ?: return
        pendingCredentialSave = null
        viewModelScope.launch {
            authRepository.saveCredentials(
                userId = pending.user.id,
                fullName = pending.user.fullName,
                email = pending.user.email,
                password = pending.password
            )
            _uiState.value = _uiState.value.copy(
                savedEmail = pending.user.email,
                hasSavedCredentials = true,
                showSaveCredentialsPrompt = false
            )
            pending.onComplete()
        }
    }

    fun dismissSaveCredentialsPrompt() {
        val pending = pendingCredentialSave
        pendingCredentialSave = null
        _uiState.value = _uiState.value.copy(showSaveCredentialsPrompt = false)
        pending?.onComplete?.invoke()
    }

    fun forgetSavedCredentials() {
        viewModelScope.launch {
            authRepository.clearSavedCredentials()
            _uiState.value = _uiState.value.copy(
                savedEmail = null,
                hasSavedCredentials = false,
                successMessage = "Saved login credentials removed from this device."
            )
        }
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        termsAccepted: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            registerUseCase(fullName, email, password, confirmPassword, termsAccepted).collect { result ->
                when (result) {
                    is AuthResult.Loading -> {
                        _uiState.value = AuthUiState(isLoading = true)
                    }
                    is AuthResult.Success -> {
                        _uiState.value = AuthUiState(isLoading = false)
                        onSuccess()
                    }
                    is AuthResult.Error -> {
                        _uiState.value = AuthUiState(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun requestPasswordReset(email: String) {
        viewModelScope.launch {
            requestPasswordResetUseCase(email).collect { result ->
                when (result) {
                    is AuthResult.Loading -> {
                        _uiState.value = AuthUiState(isLoading = true)
                    }
                    is AuthResult.Success -> {
                        _uiState.value = AuthUiState(isLoading = false, successMessage = result.data)
                    }
                    is AuthResult.Error -> {
                        _uiState.value = AuthUiState(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.value = AuthUiState()
            onSuccess()
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
