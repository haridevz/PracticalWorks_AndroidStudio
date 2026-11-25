package com.example.practice17.api

import com.example.practice17.model.User
import retrofit2.Call
import retrofit2.http.DELETE
import retrofit2.http.Path

interface UsersApi {

    @DELETE("users/{id}")
    fun deleteUser(@Path("id") id: Int): Call<User>
}
