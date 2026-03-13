package com.simats.fitfusion.network

data class UserDto(
    val id: Int,
    val full_name: String,
    val email: String,
    val gender: String? = null,
    val height: Int? = null,
    val weight: Int? = null,
    val goal: String? = null
)

data class AuthResponse(
    val message: String? = null,
    val error: String? = null,
    val user: UserDto? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class SignupRequest(
    val full_name: String,
    val email: String,
    val password: String
)
