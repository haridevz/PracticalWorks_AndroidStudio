package com.example.practice22.ui

import android.content.Intent
import androidx.activity.ComponentActivity
import com.example.practice22.LoginActivity
import com.example.practice22.api.AuthApi
import com.example.practice22.api.RetrofitClient
import com.example.practice22.data.AuthRepository
import com.example.practice22.data.TokenStorage

abstract class SessionActivity : ComponentActivity() {
    protected val tokenStorage by lazy { TokenStorage(applicationContext) }
    protected val apiClient by lazy { RetrofitClient(tokenStorage) }
    protected val authRepository by lazy {
        AuthRepository(apiClient.create(AuthApi::class.java), tokenStorage)
    }

    protected suspend fun returnToSignIn() {
        authRepository.logout()
        startActivity(Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
