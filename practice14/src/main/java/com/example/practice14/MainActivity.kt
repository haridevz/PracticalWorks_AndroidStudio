package com.example.practice14

import android.app.Activity
import android.os.Bundle
import android.util.Log
import com.example.practice14.api.RetrofitClient
import com.example.practice14.model.QuotesResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadQuotes()
    }

    private fun loadQuotes() {
        Log.d(TAG, "Запрос списка цитат")
        RetrofitClient.quotesApi.getQuotes(LIMIT).enqueue(object : Callback<QuotesResponse> {

            override fun onResponse(call: Call<QuotesResponse>, response: Response<QuotesResponse>) {
                val body = response.body()
                if (!response.isSuccessful || body == null) {
                    Log.e(TAG, "Ошибка: HTTP ${response.code()}")
                    return
                }
                Log.d(TAG, "Получено цитат: ${body.quotes.size} из ${body.total}")
                body.quotes.forEachIndexed { index, quote ->
                    Log.d(TAG, "${index + 1}. Автор: ${quote.author}")
                    Log.d(TAG, "   Цитата: ${quote.quote}")
                }
            }

            override fun onFailure(call: Call<QuotesResponse>, t: Throwable) {
                Log.e(TAG, "Ошибка сети: ${t.message}", t)
            }
        })
    }

    companion object {
        private const val TAG = "Practice14"
        private const val LIMIT = 30
    }
}
