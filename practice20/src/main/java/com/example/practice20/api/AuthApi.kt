package com.example.practice20.api

import com.example.practice20.model.AuthResponse
import com.example.practice20.model.LoginRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("users/auth-with-password")
    suspend fun login(@Body request: LoginRequest): AuthResponse
}
