package com.example.sentry.data.network

import retrofit2.http.GET
import retrofit2.http.Path

interface XposedOrNotApi {
    @GET("v1/check-email/{email}")
    suspend fun checkEmail(@Path("email") email: String): CheckEmailResponseDto
}
