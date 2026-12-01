package com.example.mindbridgeapp.feature.home

import com.example.mindbridgeapp.domain.model.StudentWellnessStatus

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val wellnessStatus: StudentWellnessStatus) : HomeUiState
    data class Error(val message: String) : HomeUiState
}
