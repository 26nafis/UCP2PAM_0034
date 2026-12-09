package com.example.ternakku.data.model

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
    data class Unauthorized(val message: String = "Sesi Anda telah berakhir. Silakan login kembali.") : ApiResult<Nothing>()
}
