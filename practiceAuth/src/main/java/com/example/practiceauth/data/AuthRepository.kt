package com.example.practiceauth.data

import com.example.practiceauth.api.AuthApi
import com.example.practiceauth.model.LoginRequest
import com.example.practiceauth.model.User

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
