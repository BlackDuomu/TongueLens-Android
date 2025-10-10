package com.example.tonguediagnosisfrontend.net

data class ApiResponse<T>(
    val code: Int,
    val message: String?,
    val data: T?,
    val success: Boolean?
)