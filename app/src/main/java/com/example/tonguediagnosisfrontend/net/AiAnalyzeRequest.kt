package com.example.tonguediagnosisfrontend.net

data class AiAnalyzeRequest(
    val imageId: Long,
    val imageUrl: String? = null,
    val imageBase64: String? = null,
    val requestId: String? = null,
    val options: Map<String, Any>? = null
)
