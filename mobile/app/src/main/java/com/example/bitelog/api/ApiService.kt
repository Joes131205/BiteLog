package com.example.bitelog.api

import com.example.bitelog.data.requests.LoginRequest
import com.example.bitelog.data.requests.RegisterRequest
import com.example.bitelog.data.requests.FoodRequest
import com.example.bitelog.data.requests.StallRequest

import com.example.bitelog.data.responses.LoginResponse
import com.example.bitelog.data.responses.RegisterResponse
import com.example.bitelog.data.responses.FoodListResponse
import com.example.bitelog.data.responses.FoodDetailResponse
import com.example.bitelog.data.responses.StallListResponse
import com.example.bitelog.data.responses.StallDetailResponse
import com.example.bitelog.data.responses.UserResponse

import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // --- Authentication ---
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @GET("auth/me")
    suspend fun getMe(@Header("Authorization") token: String): Response<UserResponse>

    // --- Foods ---
    @GET("foods")
    suspend fun getAllFoods(@Header("Authorization") token: String): Response<FoodListResponse>

    @POST("foods")
    suspend fun createFood(
        @Header("Authorization") token: String,
        @Body request: FoodRequest
    ): Response<FoodDetailResponse>

    @GET("foods/{foodId}")
    suspend fun getFoodById(
        @Header("Authorization") token: String,
        @Path("foodId") id: String
    ): Response<FoodDetailResponse>

    @PUT("foods/{foodId}")
    suspend fun updateFood(
        @Header("Authorization") token: String,
        @Path("foodId") id: String,
        @Body request: FoodRequest
    ): Response<FoodDetailResponse>

    @DELETE("foods/{foodId}")
    suspend fun deleteFood(
        @Header("Authorization") token: String,
        @Path("foodId") id: String
    ): Response<FoodDetailResponse>

    // --- Stalls ---
    @GET("stalls")
    suspend fun getAllStalls(@Header("Authorization") token: String): Response<StallListResponse>

    @POST("stalls")
    suspend fun createStall(
        @Header("Authorization") token: String,
        @Body request: StallRequest
    ): Response<StallDetailResponse>

    @GET("stalls/{stallId}")
    suspend fun getStallById(
        @Header("Authorization") token: String,
        @Path("stallId") id: String
    ): Response<StallDetailResponse>

    @PUT("stalls/{stallId}")
    suspend fun updateStall(
        @Header("Authorization") token: String,
        @Path("stallId") id: String,
        @Body request: StallRequest
    ): Response<StallDetailResponse>

    @DELETE("stalls/{stallId}")
    suspend fun deleteStall(
        @Header("Authorization") token: String,
        @Path("stallId") id: String
    ): Response<StallDetailResponse>
}