package com.example.sentry.ui.navigation

object SentryDestinations {
    const val CHECK = "check"
    const val HISTORY = "history"
    const val DETAIL_ROUTE = "detail/{email}"
    fun detail(email: String) = "detail/$email"
}
