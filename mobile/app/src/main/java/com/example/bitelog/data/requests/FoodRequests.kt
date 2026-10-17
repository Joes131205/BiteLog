package com.example.bitelog.data.requests

data class FoodRequest(
    val stallId: String,
    val name: String,
    val note: String? = null,
    val price: Double? = null,
    val rating: Int? = null,
    val imageUrl: String? = null
)

