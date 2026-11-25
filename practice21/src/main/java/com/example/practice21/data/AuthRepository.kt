package com.example.practice21.data

import com.example.practice21.api.AuthApi
import com.example.practice21.model.LoginRequest
import com.example.practice21.model.User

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
