package com.example.sentry.data

sealed class BreachResult {
    data object Clean : BreachResult()
    data class Found(val breaches: List<String>) : BreachResult()
    data class Error(val message: String) : BreachResult()
}
