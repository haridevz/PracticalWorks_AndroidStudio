package com.example.practice19.data

import com.example.practice19.api.QuotesApi
import com.example.practice19.model.QuotesResponse

class QuotesRepository(private val quotesApi: QuotesApi) {

    suspend fun getQuotes(page: Int = 1, perPage: Int = 30): QuotesResponse {
        return quotesApi.getQuotes(page, perPage)
    }
}
