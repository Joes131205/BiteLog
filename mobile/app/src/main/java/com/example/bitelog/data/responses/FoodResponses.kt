package com.example.bitelog.data.responses

import com.example.bitelog.data.models.Food

data class FoodListResponse(
    val success: Boolean,
    val foods: List<Food>
)

data class FoodDetailResponse(
    val success: Boolean,
    val food: Food?
)