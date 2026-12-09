package com.example.ternakku.data.remote

import com.example.ternakku.data.model.DeleteHewanResponse
import com.example.ternakku.data.model.HewanListResponse
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.HewanSingleResponse
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TernakApiService {

    // === AUTH (Authentication) ===
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    // === HEWAN / KATALOG (CRUDS - dilindungi JWT Authorization) ===
    @GET("hewan")
    suspend fun getAllHewan(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanSingleResponse>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanSingleResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanSingleResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<DeleteHewanResponse>
}
