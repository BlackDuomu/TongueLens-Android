package com.example.tonguediagnosisfrontend.net

data class UploadResultDTO(
    val id: Long,
    val objectUrl: String,
    val originalName: String,
    val uploadedAt: String,
    val fileSize: Long,
    val contentType: String
)

