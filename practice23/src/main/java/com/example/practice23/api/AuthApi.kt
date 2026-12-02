package com.example.practice23.api

import com.example.practice23.model.AuthResponse
import com.example.practice23.model.LoginRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("users/auth-with-password")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("users/auth-refresh")
    suspend fun refresh(): AuthResponse
}
