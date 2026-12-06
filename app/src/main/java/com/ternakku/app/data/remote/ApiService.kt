package com.ternakku.app.data.remote

import com.ternakku.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("hewan")
    suspend fun getKatalog(
        @Query("search") search: String? = null
    ): Response<KatalogListResponse>

    @GET("hewan/{id}")
    suspend fun getKatalogById(@Path("id") id: Int): Response<KatalogDetailResponse>

    @POST("hewan")
    suspend fun createKatalog(@Body request: KatalogRequest): Response<KatalogDetailResponse>

    @PUT("hewan/{id}")
    suspend fun updateKatalog(
        @Path("id") id: Int,
        @Body request: KatalogRequest
    ): Response<KatalogDetailResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteKatalog(@Path("id") id: Int): Response<BaseResponse>
}