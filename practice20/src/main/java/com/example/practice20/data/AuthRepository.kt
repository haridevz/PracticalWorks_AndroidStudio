package com.example.practice20.data

import com.example.practice20.api.AuthApi
import com.example.practice20.model.LoginRequest
import com.example.practice20.model.User

class AuthRepository(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage
) {

    suspend fun login(email: String, password: String): User {
        val response = authApi.login(LoginRequest(identity = email, password = password))
        tokenStorage.saveSession(response.token, email)
        return response.record
    }

    suspend fun logout() {
        tokenStorage.clear()
    }
}
