package com.example.practice23.data

import com.example.practice23.api.AuthApi
import com.example.practice23.model.LoginRequest
import com.example.practice23.model.User

class AuthRepository(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage
) {
    suspend fun login(email: String, password: String) {
        val response = authApi.login(LoginRequest(identity = email, password = password))
        tokenStorage.saveToken(response.token)
    }

    suspend fun getProfile(): User {
        val response = authApi.refresh()
        tokenStorage.saveToken(response.token)
        return response.record
    }

    suspend fun logout() = tokenStorage.clear()
}
