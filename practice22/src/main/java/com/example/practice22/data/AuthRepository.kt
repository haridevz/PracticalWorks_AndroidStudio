package com.example.practice22.data

import com.example.practice22.api.AuthApi
import com.example.practice22.model.LoginRequest

class AuthRepository(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage
) {
    suspend fun login(email: String, password: String) {
        val response = authApi.login(LoginRequest(identity = email, password = password))
        tokenStorage.saveToken(response.token)
    }

    suspend fun logout() = tokenStorage.clear()
}
