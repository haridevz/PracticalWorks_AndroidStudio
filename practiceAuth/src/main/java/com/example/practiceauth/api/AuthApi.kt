package com.example.practiceauth.api

import com.example.practiceauth.model.AuthResponse
import com.example.practiceauth.model.LoginRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("users/auth-with-password")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("users/auth-refresh")
    suspend fun refresh(): AuthResponse
}
