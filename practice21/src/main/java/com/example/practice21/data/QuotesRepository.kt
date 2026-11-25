package com.example.practice21.data

import com.example.practice21.api.QuotesApi
import com.example.practice21.model.QuotesResponse

class QuotesRepository(private val quotesApi: QuotesApi) {

    suspend fun getQuotes(page: Int = 1, perPage: Int = 30): QuotesResponse {
        return quotesApi.getQuotes(page, perPage)
    }
}
