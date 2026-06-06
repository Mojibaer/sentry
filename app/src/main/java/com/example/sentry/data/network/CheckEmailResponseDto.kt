package com.example.sentry.data.network

data class CheckEmailResponseDto(
    val breaches: List<List<String>>?,
    val email: String?,
    val status: String?
)
