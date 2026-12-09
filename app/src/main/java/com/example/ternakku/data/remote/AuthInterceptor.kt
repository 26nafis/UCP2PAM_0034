package com.example.ternakku.data.remote

import com.example.ternakku.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Layer Authorization: menyisipkan JWT token (Bearer) secara otomatis
 * ke setiap request API yang membutuhkan autentikasi.
 */
class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = sessionManager.getToken()

        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")

        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
