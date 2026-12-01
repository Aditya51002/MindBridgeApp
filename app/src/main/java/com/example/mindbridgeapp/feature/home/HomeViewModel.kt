package com.example.mindbridgeapp.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.common.DispatcherProvider
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.domain.usecase.GetWellnessStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getWellnessStatusUseCase: GetWellnessStatusUseCase,
    dispatcherProvider: DispatcherProvider
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = getWellnessStatusUseCase()
        .map { result ->
            when (result) {
                is Result.Loading -> HomeUiState.Loading
                is Result.Success -> HomeUiState.Success(result.data)
                is Result.Error -> HomeUiState.Error(result.message ?: "An unexpected error occurred")
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.Loading
        )
}
