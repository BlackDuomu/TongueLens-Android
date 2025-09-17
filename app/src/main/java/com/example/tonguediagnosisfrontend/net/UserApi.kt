package com.example.tonguediagnosisfrontend.net

import retrofit2.Response
import retrofit2.http.GET

interface UserApi {
    @GET("user/me")
    suspend fun me(): Response<ApiResponse<UserDto>>
}

