package com.example.sentry.ui.check

sealed class CheckUiState {
    data object Idle : CheckUiState()
    data object Loading : CheckUiState()
    data object Clean : CheckUiState()
    data class Found(val email: String, val breaches: List<String>) : CheckUiState()
    data class Error(val message: String) : CheckUiState()
}
