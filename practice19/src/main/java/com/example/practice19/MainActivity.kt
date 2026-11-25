package com.example.practice19

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.practice19.api.RetrofitClient
import com.example.practice19.data.AuthRepository
import com.example.practice19.data.QuotesRepository
import com.example.practice19.data.TokenStorage
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class MainActivity : ComponentActivity() {

    private lateinit var tokenStorage: TokenStorage
    private lateinit var authRepository: AuthRepository
    private lateinit var quotesRepository: QuotesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tokenStorage = TokenStorage(this)
        val retrofitClient = RetrofitClient(tokenStorage)
        authRepository = AuthRepository(retrofitClient.authApi, tokenStorage)
        quotesRepository = QuotesRepository(retrofitClient.quotesApi)

        lifecycleScope.launch {
            Log.d(TAG, "Адрес API: ${RetrofitClient.BASE_URL}")
            if (!ensureAuthorized()) return@launch
            loadQuotes(retryOnUnauthorized = true)
        }
    }

    private suspend fun ensureAuthorized(): Boolean {
        val savedToken = tokenStorage.getToken()
        if (!savedToken.isNullOrEmpty()) {
            Log.d(TAG, "DataStore: найден сохранённый токен ${maskToken(savedToken)}")
            Log.d(TAG, "DataStore: email пользователя ${tokenStorage.getEmail()}")
            Log.d(TAG, "Повторная авторизация не требуется")
            return true
        }
        Log.d(TAG, "DataStore: токен не найден, выполняется вход как $EMAIL")
        return login()
    }

    private suspend fun login(): Boolean {
        return try {
            val user = authRepository.login(EMAIL, PASSWORD)
            Log.d(TAG, "Авторизация успешна")
            Log.d(TAG, "Пользователь: ${user.name} (${user.email}), id=${user.id}")
            Log.d(TAG, "DataStore: токен сохранён ${maskToken(tokenStorage.getToken())}")
            true
        } catch (e: HttpException) {
            Log.e(TAG, "Ошибка авторизации: HTTP ${e.code()} ${errorMessage(e)}")
            false
        } catch (e: IOException) {
            Log.e(TAG, "Ошибка сети при авторизации: ${e.message}", e)
            false
        }
    }

    private suspend fun loadQuotes(retryOnUnauthorized: Boolean) {
        try {
            Log.d(TAG, "Запрос списка цитат")
            val response = quotesRepository.getQuotes()
            Log.d(TAG, "Получено цитат: ${response.items.size} из ${response.totalItems} (страница ${response.page} из ${response.totalPages})")
            response.items.forEachIndexed { index, quote ->
                Log.d(TAG, "${index + 1}. Автор: ${quote.author}")
                Log.d(TAG, "   Цитата: ${quote.quote}")
            }
        } catch (e: HttpException) {
            if (e.code() == 401 && retryOnUnauthorized) {
                Log.w(TAG, "Токен недействителен (HTTP 401), очищаем DataStore и входим заново")
                authRepository.logout()
                if (login()) loadQuotes(retryOnUnauthorized = false)
            } else {
                Log.e(TAG, "Ошибка получения цитат: HTTP ${e.code()} ${errorMessage(e)}")
            }
        } catch (e: IOException) {
            Log.e(TAG, "Ошибка сети: ${e.message}", e)
        }
    }

    private fun errorMessage(e: HttpException): String {
        val body = e.response()?.errorBody()?.string().orEmpty()
        return try {
            JSONObject(body).optString("message", body)
        } catch (ex: Exception) {
            body
        }
    }

    private fun maskToken(token: String?): String {
        if (token.isNullOrEmpty()) return "<пусто>"
        return token.take(16) + "..." + token.takeLast(6)
    }

    companion object {
        private const val TAG = "Practice19"
        private const val EMAIL = "sokolov07sasa04@gmail.com"
        private const val PASSWORD = "12345678"
    }
}
