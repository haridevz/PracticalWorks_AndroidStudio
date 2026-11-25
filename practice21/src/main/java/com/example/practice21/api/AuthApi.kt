package com.example.practice21.api

import com.example.practice21.model.AuthResponse
import com.example.practice21.model.LoginRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("users/auth-with-password")
    suspend fun login(@Body request: LoginRequest): AuthResponse
}
