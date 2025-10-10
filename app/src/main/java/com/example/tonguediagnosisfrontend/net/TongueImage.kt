package com.example.tonguediagnosisfrontend.net

data class TongueImage(
    val id: Long,
    val userId: Long,
    val objectUrl: String,
    val originalName: String,
    val hash: String?,
    val fileSize: Long?,
    val uploadedAt: String
)

