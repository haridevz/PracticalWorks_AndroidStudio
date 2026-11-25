package com.example.practice19.api

import com.example.practice19.model.AuthResponse
import com.example.practice19.model.LoginRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("users/auth-with-password")
    suspend fun login(@Body request: LoginRequest): AuthResponse
}
