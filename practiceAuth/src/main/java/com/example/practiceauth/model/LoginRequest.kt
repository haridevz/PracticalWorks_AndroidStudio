package com.example.practiceauth.model

data class LoginRequest(
    val identity: String,
    val password: String
)
