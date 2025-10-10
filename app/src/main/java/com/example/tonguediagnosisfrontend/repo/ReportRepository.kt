package com.example.tonguediagnosisfrontend.repo

import android.content.Context
import com.example.tonguediagnosisfrontend.net.AiAnalyzeRequest
import com.example.tonguediagnosisfrontend.net.AiApi
import com.example.tonguediagnosisfrontend.net.PageResponse
import com.example.tonguediagnosisfrontend.net.ReportApi
import com.example.tonguediagnosisfrontend.net.ReportDTO
import com.example.tonguediagnosisfrontend.net.RetrofitProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody

class ReportRepository(context: Context) {
    private val retrofit = RetrofitProvider.get(context)
    private val aiApi = retrofit.create(AiApi::class.java)
    private val reportApi = retrofit.create(ReportApi::class.java)

    suspend fun analyze(imageId: Long): ReportDTO = withContext(Dispatchers.IO) {
        val resp = aiApi.analyze(AiAnalyzeRequest(imageId = imageId))
        if (!resp.isSuccessful) error("HTTP ${resp.code()}")
        val body = resp.body() ?: error("响应为空")
        if (!((body.code == 200) || (body.success == true))) error(body.message ?: "分析失败")
        body.data ?: error("分析无数据")
    }

    suspend fun getReport(id: Long): ReportDTO = withContext(Dispatchers.IO) {
        val resp = reportApi.getReport(id)
        if (!resp.isSuccessful) error("HTTP ${resp.code()}")
        val body = resp.body() ?: error("响应为空")
        if (!((body.code == 200) || (body.success == true))) error(body.message ?: "获取失败")
        body.data ?: error("无数据")
    }

    suspend fun listReports(page: Int, size: Int): PageResponse<ReportDTO> = withContext(Dispatchers.IO) {
        val resp = reportApi.listReports(page, size)
        if (!resp.isSuccessful) error("HTTP ${resp.code()}")
        val body = resp.body() ?: error("响应为空")
        if (!((body.code == 200) || (body.success == true))) error(body.message ?: "获取失败")
        body.data ?: error("无数据")
    }

    suspend fun getPdf(id: Long): ResponseBody = withContext(Dispatchers.IO) {
        val resp = reportApi.getPdf(id)
        if (!resp.isSuccessful) error("HTTP ${resp.code()}")
        resp.body() ?: error("PDF为空")
    }
}
