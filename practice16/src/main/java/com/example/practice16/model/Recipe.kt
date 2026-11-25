package com.example.practice16.model

data class Recipe(
    val id: Int,
    val name: String?,
    val instructions: List<String>?,
    val tags: List<String>?,
    val rating: Double?
)
