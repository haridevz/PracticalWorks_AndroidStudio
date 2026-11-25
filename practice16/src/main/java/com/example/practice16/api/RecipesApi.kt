package com.example.practice16.api

import com.example.practice16.model.Recipe
import com.example.practice16.model.UpdateRecipeRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface RecipesApi {

    @GET("recipes/{id}")
    fun getRecipe(@Path("id") id: Int): Call<Recipe>

    @PUT("recipes/{id}")
    fun updateRecipe(@Path("id") id: Int, @Body request: UpdateRecipeRequest): Call<Recipe>
}
