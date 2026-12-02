package com.example.practice22.data

import com.example.practice22.api.QuotesApi
import com.example.practice22.model.Quote
import com.example.practice22.model.QuoteUpdate

class QuotesRepository(private val quotesApi: QuotesApi) {
    suspend fun getQuotes(): List<Quote> {
        val firstPage = quotesApi.getQuotes()
        return buildList {
            addAll(firstPage.items)
            for (page in 2..firstPage.totalPages) {
                addAll(quotesApi.getQuotes(page = page).items)
            }
        }
    }

    suspend fun getQuote(id: String): Quote = quotesApi.getQuote(id)

    suspend fun updateQuote(id: String, update: QuoteUpdate): Quote = quotesApi.updateQuote(id, update)
}
