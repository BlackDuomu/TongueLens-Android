package com.example.tonguediagnosisfrontend.net

data class ReportDTO(
    val id: Long,
    val userId: Long,
    val tongueImageId: Long,
    val bodyType: String,
    val confidence: Double,
    val suggestions: List<String>,
    val heatmapUrl: String?,
    val pdfUrl: String?,
    val status: String?,
    val modelVersion: String?,
    val createdAt: String,
    val updatedAt: String
)

