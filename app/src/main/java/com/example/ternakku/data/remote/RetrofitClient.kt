package com.example.ternakku.data.remote

import com.example.ternakku.data.local.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RetrofitClient(
    private val sessionManager: SessionManager
) {
    private var cachedBaseUrl: String? = null
    private var cachedService: TernakApiService? = null

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    fun getApiService(): TernakApiService {
        val currentUrl = sessionManager.getBaseUrl()
        val existing = cachedService
        if (existing != null && cachedBaseUrl == currentUrl) {
            return existing
        }

        val retrofit = Retrofit.Builder()
            .baseUrl(currentUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        return retrofit.create(TernakApiService::class.java).also {
            cachedBaseUrl = currentUrl
            cachedService = it
        }
    }
}
