package com.example.practice21

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.practice21.api.RetrofitClient
import com.example.practice21.data.AuthRepository
import com.example.practice21.data.QuotesRepository
import com.example.practice21.data.TokenStorage
import com.example.practice21.databinding.ActivityQuotesBinding
import com.example.practice21.model.Quote
import com.example.practice21.ui.QuotesAdapter
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class QuotesActivity : ComponentActivity() {

    private lateinit var binding: ActivityQuotesBinding
    private lateinit var authRepository: AuthRepository
    private lateinit var quotesRepository: QuotesRepository
    private val quotesAdapter = QuotesAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuotesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.quotesRecyclerView.adapter = quotesAdapter

        val tokenStorage = TokenStorage(this)
        val retrofitClient = RetrofitClient(tokenStorage)
        authRepository = AuthRepository(retrofitClient.authApi, tokenStorage)
        quotesRepository = QuotesRepository(retrofitClient.quotesApi)

        loadQuotes()
    }

    private fun loadQuotes() {
        lifecycleScope.launch {
            showLoading()
            try {
                val response = quotesRepository.getQuotes()
                Log.d(TAG, "Получено цитат: ${response.items.size} из ${response.totalItems}")
                showQuotes(response.items)
            } catch (e: HttpException) {
                if (e.code() == 401) {
                    Log.w(TAG, "Токен недействителен (HTTP 401), возврат на экран входа")
                    authRepository.logout()
                    openLogin()
                } else {
                    showError("Ошибка получения цитат: ${errorMessage(e)}")
                }
            } catch (e: IOException) {
                Log.e(TAG, "Ошибка сети: ${e.message}", e)
                showError(getString(R.string.error_no_connection))
            }
        }
    }

    private fun openLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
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
        private const val TAG = "Practice21"
    }
}
