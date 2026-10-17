package com.example.bitelog.data.requests

data class StallRequest (
    val name: String,
    val stallNote: String? = null,
    val locationNote: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val imageUrl: String? = null
)