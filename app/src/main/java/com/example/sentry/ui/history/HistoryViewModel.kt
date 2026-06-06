package com.example.sentry.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.sentry.SentryApplication
import com.example.sentry.data.BreachRepository
import com.example.sentry.data.local.BreachCheckEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val repository: BreachRepository
) : ViewModel() {

    val entries: StateFlow<List<BreachCheckEntity>> = repository.observeHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun delete(email: String) {
        viewModelScope.launch { repository.delete(email) }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clearHistory() }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SentryApplication
                HistoryViewModel(app.repository)
            }
        }
    }
}
