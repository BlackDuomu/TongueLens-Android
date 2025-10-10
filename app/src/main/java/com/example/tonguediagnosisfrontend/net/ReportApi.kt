package com.example.tonguediagnosisfrontend.net

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ReportApi {
    @GET("report/{id}")
    suspend fun getReport(@Path("id") id: Long): Response<ApiResponse<ReportDTO>>

    @GET("report/list")
    suspend fun listReports(@Query("page") page: Int = 0, @Query("size") size: Int = 20): Response<ApiResponse<PageResponse<ReportDTO>>>

    @GET("report/{id}/pdf")
    suspend fun getPdf(@Path("id") id: Long): Response<ResponseBody>
}

