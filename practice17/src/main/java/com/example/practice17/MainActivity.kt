package com.example.practice17

import android.app.Activity
import android.os.Bundle
import android.util.Log
import com.example.practice17.api.RetrofitClient
import com.example.practice17.model.User
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deleteUser()
    }

    private fun deleteUser() {
        Log.d(TAG, "Удаление пользователя с ID $USER_ID")
        RetrofitClient.usersApi.deleteUser(USER_ID).enqueue(object : Callback<User> {

            override fun onResponse(call: Call<User>, response: Response<User>) {
                val user = response.body()
                if (!response.isSuccessful || user == null) {
                    Log.e(TAG, "Ошибка: HTTP ${response.code()}")
                    return
                }
                Log.d(TAG, "ID: ${user.id}")
                Log.d(TAG, "Пользователь: ${user.firstName} ${user.lastName}")
                Log.d(TAG, "Логин: ${user.username}")
                Log.d(TAG, "Email: ${user.email}")
                Log.d(TAG, "isDeleted: ${user.isDeleted}")
                Log.d(TAG, "deletedOn: ${user.deletedOn}")
                if (user.isDeleted == true) {
                    Log.d(TAG, "Пользователь с ID $USER_ID успешно удалён")
                } else {
                    Log.w(TAG, "Сервер не подтвердил удаление пользователя с ID $USER_ID")
                }
            }

            override fun onFailure(call: Call<User>, t: Throwable) {
                Log.e(TAG, "Ошибка сети: ${t.message}", t)
            }
        })
    }

    companion object {
        private const val TAG = "Practice17"
        private const val USER_ID = 8
    }
}
