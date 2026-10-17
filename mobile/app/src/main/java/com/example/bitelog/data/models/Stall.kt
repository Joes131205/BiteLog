package com.example.bitelog.data.models

data class Stall(
    val id: String,
    val userId: String,
    val name: String,
    val stallNote: String?,
    val locationNote: String?,
    val latitude: Double?,
    val longitude: Double?,
    val imageUrl: String?,
    val createdAt: String,
    val updatedAt: String
)