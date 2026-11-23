package com.example.mindbridgeapp.feature.auth.domain.model

sealed interface AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>
    data class Error(val message: String, val cause: Throwable? = null) : AuthResult<Nothing>
    data object Loading : AuthResult<Nothing>
}
