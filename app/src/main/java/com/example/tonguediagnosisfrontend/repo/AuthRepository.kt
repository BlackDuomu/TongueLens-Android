package com.example.tonguediagnosisfrontend.repo

import com.example.tonguediagnosisfrontend.net.AuthApi
import com.example.tonguediagnosisfrontend.net.LoginRequest
import com.example.tonguediagnosisfrontend.net.RegisterRequest
import com.example.tonguediagnosisfrontend.net.TokenPrefs
import com.example.tonguediagnosisfrontend.net.UserDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Response

class AuthRepository(
    private val authApi: AuthApi,
    private val tokenPrefs: TokenPrefs
) {

    // 返回非空 UserDto（来自 LoginData 的 userId + username）
    suspend fun login(username: String, password: String): UserDto = withContext(Dispatchers.IO) {
        val resp = authApi.login(LoginRequest(username, password))
        if (resp.isSuccessful) {
            val body = resp.body() ?: error("响应为空")
            val data = body.data ?: error(body.message ?: "登录无数据")
            if (body.code == 200 || body.success == true) {
                tokenPrefs.saveToken(data.token)
                tokenPrefs.saveLastAccount(data.username)
                UserDto(id = data.userId, username = data.username)
            } else error(body.message ?: "登录失败")
        } else {
            error(extractApiMessage(resp) ?: "请求失败(${resp.code()})")
        }
    }

    // 与 API.md 对齐：register 返回 ApiResponse<Void>，此处返回 Unit。成功后不保存 token，由调用方决定是否自动登录。
    suspend fun register(username: String, password: String): Unit = withContext(Dispatchers.IO) {
        val resp = authApi.register(RegisterRequest(username, password))
        if (resp.isSuccessful) {
            val body = resp.body() ?: error("响应为空")
            if (body.code == 200 || body.success == true) {
                tokenPrefs.saveLastAccount(username)
                return@withContext
            } else error(body.message ?: "注册失败")
        } else {
            error(extractApiMessage(resp) ?: "请求失败(${resp.code()})")
        }
    }

    suspend fun anonymous(): UserDto = withContext(Dispatchers.IO) {
        val resp = authApi.anonymous()
        if (resp.isSuccessful) {
            val body = resp.body() ?: error("响应为空")
            val data = body.data ?: error(body.message ?: "匿名无数据")
            if (body.code == 200 || body.success == true) {
                tokenPrefs.saveToken(data.token)
                tokenPrefs.saveLastAccount(data.username)
                UserDto(id = data.userId, username = data.username)
            } else error(body.message ?: "匿名登录失败")
        } else {
            error(extractApiMessage(resp) ?: "请求失败(${resp.code()})")
        }
    }

    fun clearToken() = tokenPrefs.clear()

    private fun extractApiMessage(resp: Response<*>): String? {
        val raw = resp.errorBody().readTextOrNull()
        return try {
            if (raw.isNullOrBlank()) null
            else JSONObject(raw).optString("message").takeIf { it.isNotBlank() }
        } catch (_: Exception) { null }
    }

    private fun ResponseBody?.readTextOrNull(): String? = try { this?.string() } catch (_: Exception) { null }
}
