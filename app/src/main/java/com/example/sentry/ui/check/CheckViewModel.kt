package com.example.sentry.ui.check

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.sentry.SentryApplication
import com.example.sentry.data.BreachRepository
import com.example.sentry.data.BreachResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CheckViewModel(
    private val repository: BreachRepository
) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _uiState = MutableStateFlow<CheckUiState>(CheckUiState.Idle)
    val uiState: StateFlow<CheckUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _email.value = value
        if (_uiState.value !is CheckUiState.Idle) {
            _uiState.value = CheckUiState.Idle
        }
    }

    fun check() {
        val target = _email.value.trim()
        if (!isValidEmail(target)) {
            _uiState.value = CheckUiState.Error("Ungültige Email-Adresse")
            return
        }
        viewModelScope.launch {
            _uiState.value = CheckUiState.Loading
            _uiState.value = when (val result = repository.checkEmail(target)) {
                BreachResult.Clean -> CheckUiState.Clean
                is BreachResult.Found -> CheckUiState.Found(target, result.breaches)
                is BreachResult.Error -> CheckUiState.Error(result.message)
            }
        }
    }

    private fun isValidEmail(value: String): Boolean =
        android.util.Patterns.EMAIL_ADDRESS.matcher(value).matches()

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SentryApplication
                CheckViewModel(app.repository)
            }
        }
    }
}
