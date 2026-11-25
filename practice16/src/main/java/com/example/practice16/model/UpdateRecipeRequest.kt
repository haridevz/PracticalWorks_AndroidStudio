package com.example.practice16.model

data class UpdateRecipeRequest(
    val name: String,
    val instructions: List<String>,
    val tags: List<String>,
    val rating: Double
)
