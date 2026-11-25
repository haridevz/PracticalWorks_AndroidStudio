package com.example.practice15

import android.app.Activity
import android.os.Bundle
import android.util.Log
import com.example.practice15.api.RetrofitClient
import com.example.practice15.model.AddProductRequest
import com.example.practice15.model.Product
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        addProduct()
    }

    private fun addProduct() {
        val request = AddProductRequest(
            title = "Офисное кресло Comfort-Т",
            price = 14200.0,
            category = "Офисная мебель",
            stock = 3
        )
        Log.d(TAG, "Отправка нового товара: ${request.title}")
        RetrofitClient.productsApi.addProduct(request).enqueue(object : Callback<Product> {

            override fun onResponse(call: Call<Product>, response: Response<Product>) {
                val product = response.body()
                if (!response.isSuccessful || product == null) {
                    Log.e(TAG, "Ошибка: HTTP ${response.code()}")
                    return
                }
                Log.d(TAG, "Товар добавлен")
                Log.d(TAG, "ID: ${product.id}")
                Log.d(TAG, "Название: ${product.title}")
                Log.d(TAG, "Цена: ${product.price}")
                Log.d(TAG, "Категория: ${product.category}")
                Log.d(TAG, "Количество на складе: ${product.stock}")
            }

            override fun onFailure(call: Call<Product>, t: Throwable) {
                Log.e(TAG, "Ошибка сети: ${t.message}", t)
            }
        })
    }

    companion object {
        private const val TAG = "Practice15"
    }
}
