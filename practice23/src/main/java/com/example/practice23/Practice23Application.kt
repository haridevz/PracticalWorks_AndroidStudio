package com.example.practice23

import android.app.Application
import com.example.practice23.api.RetrofitClient
import com.example.practice23.data.AuthRepository
import com.example.practice23.data.TokenStorage

class Practice23Application : Application() {
    val tokenStorage by lazy { TokenStorage(this) }
    val authRepository by lazy {
        AuthRepository(RetrofitClient(tokenStorage).authApi, tokenStorage)
    }
}
