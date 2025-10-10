package com.example.tonguediagnosisfrontend.repo

import android.content.Context
import com.example.tonguediagnosisfrontend.net.RetrofitProvider
import com.example.tonguediagnosisfrontend.net.TongueApi
import com.example.tonguediagnosisfrontend.net.TongueImage
import com.example.tonguediagnosisfrontend.net.UploadResultDTO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class TongueRepository(context: Context) {
    private val api = RetrofitProvider.get(context).create(TongueApi::class.java)

    suspend fun upload(file: File): UploadResultDTO = withContext(Dispatchers.IO) {
        val contentType = when (file.extension.lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            else -> "application/octet-stream"
        }.toMediaTypeOrNull()
        val req = file.asRequestBody(contentType)
        val part = MultipartBody.Part.createFormData("file", file.name, req)
        val resp = api.upload(part)
        if (!resp.isSuccessful) error("HTTP ${resp.code()}")
        val body = resp.body() ?: error("响应为空")
        if (!((body.code == 200) || (body.success == true))) error(body.message ?: "上传失败")
        body.data ?: error("上传无数据")
    }

    suspend fun listImages(page: Int, size: Int) = withContext(Dispatchers.IO) {
        val resp = api.listImages(page, size)
        if (!resp.isSuccessful) error("HTTP ${resp.code()}")
        val body = resp.body() ?: error("响应为空")
        if (!((body.code == 200) || (body.success == true))) error(body.message ?: "获取失败")
        body.data
    }

    suspend fun getImage(id: Long): TongueImage = withContext(Dispatchers.IO) {
        val resp = api.getImage(id)
        if (!resp.isSuccessful) error("HTTP ${resp.code()}")
        val body = resp.body() ?: error("响应为空")
        if (!((body.code == 200) || (body.success == true))) error(body.message ?: "获取失败")
        body.data ?: error("无数据")
    }
}
