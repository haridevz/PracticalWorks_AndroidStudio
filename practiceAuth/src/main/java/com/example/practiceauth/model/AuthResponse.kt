package com.example.practiceauth.model

data class AuthResponse(
    val token: String,
    val record: User
)
