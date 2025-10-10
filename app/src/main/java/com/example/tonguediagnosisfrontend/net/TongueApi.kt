package com.example.tonguediagnosisfrontend.net

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface TongueApi {
    @Multipart
    @POST("tongue/upload")
    suspend fun upload(@Part file: MultipartBody.Part): Response<ApiResponse<UploadResultDTO>>

    @GET("tongue/images")
    suspend fun listImages(@Query("page") page: Int = 0, @Query("size") size: Int = 10): Response<ApiResponse<PageResponse<TongueImage>>>

    @GET("tongue/images/{id}")
    suspend fun getImage(@Path("id") id: Long): Response<ApiResponse<TongueImage>>

    @DELETE("tongue/images/{id}")
    suspend fun deleteImage(@Path("id") id: Long): Response<ApiResponse<Void>>
}

