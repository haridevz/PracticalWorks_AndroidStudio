package com.example.practice19.model

data class QuotesResponse(
    val page: Int,
    val perPage: Int,
    val totalPages: Int,
    val totalItems: Int,
    val items: List<Quote>
)
