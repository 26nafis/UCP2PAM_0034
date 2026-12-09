package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.model.ApiErrorResponse
import com.example.ternakku.data.model.ApiResult
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.RetrofitClient
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

class HewanRepository(
    private val retrofitClient: RetrofitClient,
    private val sessionManager: SessionManager
) {
    private val gson = Gson()

    suspend fun getAllHewan(
        search: String? = null,
        status: String? = null
    ): ApiResult<List<HewanDto>> {
        return executeProtected {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanStatus = status?.takeIf { it == "tersedia" || it == "terjual" }
            val response = retrofitClient.getApiService().getAllHewan(cleanSearch, cleanStatus)
            handleResponse(response, "Gagal mengambil data hewan") { body ->
                ApiResult.Success(body.data, body.message)
            }
        }
    }

    suspend fun getHewanById(id: Int): ApiResult<HewanDto> {
        return executeProtected {
            val response = retrofitClient.getApiService().getHewanById(id)
            handleResponse(response, "Gagal mengambil detail hewan") { body ->
                val item = body.data
                if (item != null) {
                    ApiResult.Success(item, body.message)
                } else {
                    ApiResult.Error("Data hewan tidak ditemukan")
                }
            }
        }
    }

    suspend fun createHewan(request: HewanRequest): ApiResult<HewanDto> {
        return executeProtected {
            val response = retrofitClient.getApiService().createHewan(request)
            handleResponse(response, "Gagal menambahkan data hewan") { body ->
                val item = body.data
                if (item != null) {
                    ApiResult.Success(item, body.message ?: "Data hewan berhasil ditambahkan")
                } else {
                    ApiResult.Error("Respon server tidak lengkap")
                }
            }
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<HewanDto> {
        return executeProtected {
            val response = retrofitClient.getApiService().updateHewan(id, request)
            handleResponse(response, "Gagal memperbarui data hewan") { body ->
                val item = body.data
                if (item != null) {
                    ApiResult.Success(item, body.message ?: "Data hewan berhasil diperbarui")
                } else {
                    ApiResult.Error("Respon server tidak lengkap")
                }
            }
        }
    }

    suspend fun deleteHewan(id: Int): ApiResult<String> {
        return executeProtected {
            val response = retrofitClient.getApiService().deleteHewan(id)
            handleResponse(response, "Gagal menghapus data hewan") { body ->
                ApiResult.Success(body.message ?: "Data hewan berhasil dihapus", body.message)
            }
        }
    }

    private suspend fun <T> executeProtected(block: suspend () -> ApiResult<T>): ApiResult<T> {
        return try {
            block()
        } catch (e: IOException) {
            ApiResult.Error("Gagal terhubung ke server (${sessionManager.getBaseUrl()}). Periksa koneksi backend Anda.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Terjadi kesalahan tidak terduga")
        }
    }

    private fun <B, T> handleResponse(
        response: Response<B>,
        fallbackError: String,
        onSuccess: (B) -> ApiResult<T>
    ): ApiResult<T> {
        if (response.code() == 401 || response.code() == 403) {
            val msg = parseError(response.errorBody()?.string(), "Token tidak valid atau kadaluarsa. Silakan login ulang.")
            sessionManager.clearSession()
            return ApiResult.Unauthorized(msg)
        }

        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                return onSuccess(body)
            }
            return ApiResult.Error("Respon kosong dari server")
        }

        val errMsg = parseError(response.errorBody()?.string(), fallbackError)
        return ApiResult.Error(errMsg, response.code())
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
