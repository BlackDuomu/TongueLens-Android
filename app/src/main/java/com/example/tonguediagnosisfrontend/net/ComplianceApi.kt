package com.example.tonguediagnosisfrontend.net

import retrofit2.Response
import retrofit2.http.GET

interface ComplianceApi {
    // 无需鉴权
    @GET("compliance/disclaimer")
    suspend fun disclaimer(): Response<ApiResponse<String>>
}

