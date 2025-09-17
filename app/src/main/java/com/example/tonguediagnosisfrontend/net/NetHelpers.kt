package com.example.tonguediagnosisfrontend.net

import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Response

fun ResponseBody?.readTextOrNull(): String? =
    this?.charStream()?.use { it.readText() }

fun extractApiMessage(json: String?): String =
    try {
        if (json.isNullOrBlank()) "" else JSONObject(json).optString("message")
    } catch (_: Exception) { "" }

