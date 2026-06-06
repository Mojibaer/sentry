package com.example.sentry.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.sentry.SentryApplication
import com.example.sentry.data.BreachRepository
import com.example.sentry.data.BreachResult
import com.example.sentry.data.local.breachList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailViewModel(
    private val repository: BreachRepository,
    private val email: String
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadFromCache()
    }

    private fun loadFromCache() {
        viewModelScope.launch {
            val cached = repository.findCached(email)
            if (cached != null) {
                _uiState.value = DetailUiState.Loaded(
                    email = cached.email,
                    breaches = cached.breachList(),
                    checkedAt = cached.checkedAt
                )
            } else {
                refreshFromApi()
            }
        }
    }

    fun refresh() {
        val current = _uiState.value
        if (current is DetailUiState.Loaded && current.isRefreshing) return
        viewModelScope.launch { refreshFromApi() }
    }

    private suspend fun refreshFromApi() {
        _uiState.update { state ->
            when (state) {
                is DetailUiState.Loaded -> state.copy(isRefreshing = true)
                else -> DetailUiState.Loading
            }
        }
        _uiState.value = when (val result = repository.checkEmail(email)) {
            BreachResult.Clean -> DetailUiState.Loaded(
                email = email,
                breaches = emptyList(),
                checkedAt = System.currentTimeMillis()
            )
            is BreachResult.Found -> DetailUiState.Loaded(
                email = email,
                breaches = result.breaches,
                checkedAt = System.currentTimeMillis()
            )
            is BreachResult.Error -> DetailUiState.Error(result.message)
        }
    }

    companion object {
        fun factory(email: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SentryApplication
                DetailViewModel(app.repository, email)
            }
        }
    }
}
