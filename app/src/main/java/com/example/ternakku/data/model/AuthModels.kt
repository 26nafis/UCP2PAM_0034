package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserDto(
    val id: String,
    val username: String,
    val email: String? = null
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

data class RegisterResponse(
    val message: String? = null,
    val data: UserDto? = null
)

data class ValidationErrorItem(
    val msg: String? = null,
    val path: String? = null
)

data class ApiErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    @SerializedName("errors")
    val errors: List<ValidationErrorItem>? = null
)
