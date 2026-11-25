package com.example.practice17.model

data class User(
    val id: Int,
    val firstName: String?,
    val lastName: String?,
    val username: String?,
    val email: String?,
    val isDeleted: Boolean?,
    val deletedOn: String?
)
