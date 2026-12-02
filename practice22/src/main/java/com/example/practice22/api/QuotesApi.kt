package com.example.practice22.api

import com.example.practice22.model.Quote
import com.example.practice22.model.QuoteUpdate
import com.example.practice22.model.QuotesResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

interface QuotesApi {
    @GET("quotes/records")
    suspend fun getQuotes(
        @Query("page") page: Int = 1,
        @Query("perPage") perPage: Int = 30
    ): QuotesResponse

    @GET("quotes/records/{id}")
    suspend fun getQuote(@Path("id") id: String): Quote

    @PATCH("quotes/records/{id}")
    suspend fun updateQuote(@Path("id") id: String, @Body update: QuoteUpdate): Quote
}
