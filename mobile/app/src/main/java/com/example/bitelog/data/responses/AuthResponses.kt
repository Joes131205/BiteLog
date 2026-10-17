package com.example.bitelog.data.responses

import com.example.bitelog.data.models.User

data class LoginResponse(
    val success: Boolean,
    val message: String?,
    val token: String?,
    val user: User?
)

data class RegisterResponse(
    val success: Boolean,
    val message: String?,
    val token: String?,
    val user: User?
)

data class UserResponse(
    val success: Boolean,
    val message: String?,
    val user: User?
)