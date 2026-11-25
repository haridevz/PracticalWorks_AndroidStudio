package com.example.practice15.model

data class AddProductRequest(
    val title: String,
    val price: Double,
    val category: String,
    val stock: Int
)
