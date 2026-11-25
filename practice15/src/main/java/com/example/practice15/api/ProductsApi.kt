package com.example.practice15.api

import com.example.practice15.model.AddProductRequest
import com.example.practice15.model.Product
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ProductsApi {

    @POST("products/add")
    fun addProduct(@Body request: AddProductRequest): Call<Product>
}
