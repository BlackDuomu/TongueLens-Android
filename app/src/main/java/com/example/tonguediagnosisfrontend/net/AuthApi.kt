package com.example.tonguediagnosisfrontend.net

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<Void>>

    @POST("auth/anonymous")
    suspend fun anonymous(): Response<ApiResponse<LoginData>>
}
