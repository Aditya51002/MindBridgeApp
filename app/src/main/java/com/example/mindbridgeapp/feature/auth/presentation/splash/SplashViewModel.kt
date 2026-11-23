package com.example.mindbridgeapp.feature.auth.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.navigation.ScreenRoute
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface SplashNavTarget {
    data object Loading : SplashNavTarget
    data class Navigate(val route: String) : SplashNavTarget
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    observeAuthSessionUseCase: ObserveAuthSessionUseCase
) : ViewModel() {

    val navTarget: StateFlow<SplashNavTarget> = observeAuthSessionUseCase()
        .map { session ->
            val route = when {
                !session.isOnboardingCompleted -> ScreenRoute.Onboarding.route
                !session.isLoggedIn -> ScreenRoute.Login.route
                else -> ScreenRoute.Home.route
            }
            SplashNavTarget.Navigate(route)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SplashNavTarget.Loading
        )
}
