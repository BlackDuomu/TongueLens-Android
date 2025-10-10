package com.example.tonguediagnosisfrontend.net

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AiApi {
    @POST("ai/analyze")
    suspend fun analyze(@Body body: AiAnalyzeRequest): Response<ApiResponse<ReportDTO>>

    @GET("ai/analyze/{requestId}/status")
    suspend fun status(@Path("requestId") requestId: String): Response<ApiResponse<String>>
}

