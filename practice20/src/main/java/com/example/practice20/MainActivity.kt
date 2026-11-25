package com.example.practice20

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.practice20.api.RetrofitClient
import com.example.practice20.data.AuthRepository
import com.example.practice20.data.QuotesRepository
import com.example.practice20.data.TokenStorage
import com.example.practice20.databinding.ActivityMainBinding
import com.example.practice20.model.Quote
import com.example.practice20.ui.QuotesAdapter
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tokenStorage: TokenStorage
    private lateinit var authRepository: AuthRepository
    private lateinit var quotesRepository: QuotesRepository
    private val quotesAdapter = QuotesAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.quotesRecyclerView.adapter = quotesAdapter

        tokenStorage = TokenStorage(this)
        val retrofitClient = RetrofitClient(tokenStorage)
        authRepository = AuthRepository(retrofitClient.authApi, tokenStorage)
        quotesRepository = QuotesRepository(retrofitClient.quotesApi)

        lifecycleScope.launch {
            showLoading()
            if (!ensureAuthorized()) return@launch
            loadQuotes(retryOnUnauthorized = true)
        }
    }

    private suspend fun ensureAuthorized(): Boolean {
        val savedToken = tokenStorage.getToken()
        if (!savedToken.isNullOrEmpty()) {
            Log.d(TAG, "DataStore: найден сохранённый токен, повторная авторизация не требуется")
            return true
        }
        Log.d(TAG, "DataStore: токен не найден, выполняется вход как $EMAIL")
        return login()
    }

    private suspend fun login(): Boolean {
        return try {
            val user = authRepository.login(EMAIL, PASSWORD)
            Log.d(TAG, "Авторизация успешна: ${user.name} (${user.email})")
            true
        } catch (e: HttpException) {
            showError("Ошибка авторизации: ${errorMessage(e)}")
            false
        } catch (e: IOException) {
            Log.e(TAG, "Ошибка сети при авторизации: ${e.message}", e)
            showError("Нет соединения с сервером")
            false
        }
    }

    private suspend fun loadQuotes(retryOnUnauthorized: Boolean) {
        try {
            val response = quotesRepository.getQuotes()
            Log.d(TAG, "Получено цитат: ${response.items.size} из ${response.totalItems}")
            showQuotes(response.items)
        } catch (e: HttpException) {
            if (e.code() == 401 && retryOnUnauthorized) {
                Log.w(TAG, "Токен недействителен (HTTP 401), очищаем DataStore и входим заново")
                authRepository.logout()
                if (login()) loadQuotes(retryOnUnauthorized = false)
            } else {
                showError("Ошибка получения цитат: ${errorMessage(e)}")
            }
        } catch (e: IOException) {
            Log.e(TAG, "Ошибка сети: ${e.message}", e)
            showError("Нет соединения с сервером")
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.messageTextView.visibility = View.GONE
        binding.quotesRecyclerView.visibility = View.GONE
    }

    private fun showQuotes(quotes: List<Quote>) {
        binding.progressBar.visibility = View.GONE
        if (quotes.isEmpty()) {
            binding.quotesRecyclerView.visibility = View.GONE
            binding.messageTextView.setText(R.string.empty_quotes)
            binding.messageTextView.visibility = View.VISIBLE
            return
        }
        binding.messageTextView.visibility = View.GONE
        binding.quotesRecyclerView.visibility = View.VISIBLE
        quotesAdapter.submitList(quotes)
    }

    private fun showError(message: String) {
        Log.e(TAG, message)
        binding.progressBar.visibility = View.GONE
        binding.quotesRecyclerView.visibility = View.GONE
        binding.messageTextView.text = message
        binding.messageTextView.visibility = View.VISIBLE
    }

    private fun errorMessage(e: HttpException): String {
        val body = e.response()?.errorBody()?.string().orEmpty()
        return try {
            JSONObject(body).optString("message", body)
        } catch (ex: Exception) {
            body.ifEmpty { "HTTP ${e.code()}" }
        }
    }

    companion object {
        private const val TAG = "Practice20"
        private const val EMAIL = "sokolov07sasa04@gmail.com"
        private const val PASSWORD = "12345678"
    }
}
