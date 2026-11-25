package com.example.practice19.data

import com.example.practice19.api.AuthApi
import com.example.practice19.model.LoginRequest
import com.example.practice19.model.User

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
