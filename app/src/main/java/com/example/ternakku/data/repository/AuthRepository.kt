package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.model.ApiErrorResponse
import com.example.ternakku.data.model.ApiResult
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.UserDto
import com.example.ternakku.data.remote.RetrofitClient
import com.google.gson.Gson
import java.io.IOException

class AuthRepository(
    private val retrofitClient: RetrofitClient,
    private val sessionManager: SessionManager
) {
    private val gson = Gson()

    suspend fun login(email: String, password: String): ApiResult<UserDto> {
        return try {
            val response = retrofitClient.getApiService()
                .login(LoginRequest(email.trim(), password))

            if (response.isSuccessful) {
                val body = response.body()
                val token = body?.token
                val user = body?.user
                if (!token.isNullOrBlank() && user != null) {
                    sessionManager.saveSession(
                        token = token,
                        userId = user.id,
                        username = user.username,
                        email = email.trim()
                    )
                    ApiResult.Success(user, body.message ?: "Login berhasil")
                } else {
                    ApiResult.Error("Respon server tidak lengkap (token tidak ditemukan)")
                }
            } else {
                ApiResult.Error(parseError(response.errorBody()?.string(), "Email atau password salah"), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server. Pastikan backend aktif di ${sessionManager.getBaseUrl()}")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Terjadi kesalahan saat login")
        }
    }

    suspend fun register(username: String, email: String, password: String): ApiResult<UserDto> {
        return try {
            val response = retrofitClient.getApiService()
                .register(RegisterRequest(username.trim(), email.trim(), password))

            if (response.isSuccessful) {
                val body = response.body()
                val user = body?.data
                if (user != null) {
                    ApiResult.Success(user, body.message ?: "Registrasi berhasil! Silakan login.")
                } else {
                    ApiResult.Success(
                        UserDto(id = "", username = username.trim(), email = email.trim()),
                        body?.message ?: "Registrasi berhasil! Silakan login."
                    )
                }
            } else {
                ApiResult.Error(parseError(response.errorBody()?.string(), "Registrasi gagal"), response.code())
            }
        } catch (e: IOException) {
            ApiResult.Error("Tidak dapat terhubung ke server. Pastikan backend aktif di ${sessionManager.getBaseUrl()}")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Terjadi kesalahan saat registrasi")
        }
    }

    fun logout() {
        sessionManager.clearSession()
    }

    private fun parseError(rawBody: String?, fallback: String): String {
        if (rawBody.isNullOrBlank()) return fallback
        return try {
            val parsed = gson.fromJson(rawBody, ApiErrorResponse::class.java)
            parsed.errors?.firstOrNull()?.msg
                ?: parsed.message
                ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
