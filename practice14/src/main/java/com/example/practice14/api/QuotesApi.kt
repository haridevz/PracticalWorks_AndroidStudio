package com.example.practice14.api

import com.example.practice14.model.QuotesResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface QuotesApi {

    @GET("quotes")
    fun getQuotes(@Query("limit") limit: Int): Call<QuotesResponse>
}
