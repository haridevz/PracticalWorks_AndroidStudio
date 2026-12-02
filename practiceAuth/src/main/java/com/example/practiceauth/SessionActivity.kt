package com.example.practiceauth

import android.content.Intent
import androidx.activity.ComponentActivity
import com.example.practiceauth.api.AuthApi
import com.example.practiceauth.api.RetrofitClient
import com.example.practiceauth.data.AuthRepository
import com.example.practiceauth.data.TokenStorage

abstract class SessionActivity : ComponentActivity() {
    protected abstract val signInActivity: Class<out SignInActivity>
    protected val tokenStorage by lazy { TokenStorage(applicationContext) }
    protected val apiClient by lazy { RetrofitClient(tokenStorage) }
    protected val authRepository by lazy {
        AuthRepository(apiClient.create(AuthApi::class.java), tokenStorage)
    }

    protected suspend fun returnToSignIn() {
        authRepository.logout()
        startActivity(Intent(this, signInActivity).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
