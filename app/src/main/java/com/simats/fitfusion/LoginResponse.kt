package com.simats.fitfusion

data class LoginResponse(
    val message: String,
    val user: User
)

data class User(
    val id: Int,
    val full_name: String,
    val email: String,
    val gender: String?,
    val height: Int?,
    val weight: Int?,
    val goal: String?
)