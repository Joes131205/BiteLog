package com.example.bitelog.data.models

data class Food(
    val id: String,
    val userId: String,
    val stallId: String?,
    val name: String,
    val note: String?,
    val price: Double?,
    val rating: Int?,
    val imageUrl: String?,
    val createdAt: String,
    val updatedAt: String
)