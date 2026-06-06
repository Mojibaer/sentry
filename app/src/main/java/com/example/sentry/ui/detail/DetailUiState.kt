package com.example.sentry.ui.detail

sealed class DetailUiState {
    data object Loading : DetailUiState()
    data class Loaded(
        val email: String,
        val breaches: List<String>,
        val checkedAt: Long,
        val isRefreshing: Boolean = false
    ) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}
