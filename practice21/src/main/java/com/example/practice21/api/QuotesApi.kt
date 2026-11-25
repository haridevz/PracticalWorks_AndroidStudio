package com.example.practice21.api

import com.example.practice21.model.QuotesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface QuotesApi {

    @GET("quotes/records")
    suspend fun getQuotes(
        @Query("page") page: Int = 1,
        @Query("perPage") perPage: Int = 30
    ): QuotesResponse
}
