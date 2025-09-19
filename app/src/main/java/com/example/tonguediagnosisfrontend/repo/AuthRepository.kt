package com.example.tonguediagnosisfrontend.repo

import com.example.tonguediagnosisfrontend.net.AuthApi
import com.example.tonguediagnosisfrontend.net.LoginRequest
import com.example.tonguediagnosisfrontend.net.RegisterRequest
import com.example.tonguediagnosisfrontend.net.TokenPrefs
import com.example.tonguediagnosisfrontend.net.UserApi
import com.example.tonguediagnosisfrontend.net.UserDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Response

class AuthRepository(
    private val authApi: AuthApi,
    private val userApi: UserApi,
    private val tokenPrefs: TokenPrefs
) {

    suspend fun login(username: String, password: String): UserDto = withContext(Dispatchers.IO) {
        val resp = authApi.login(LoginRequest(username, password))
        if (resp.isSuccessful) {
            val body = resp.body() ?: error("响应为空")
            if (body.code == 0 && body.data != null) {
                tokenPrefs.saveToken(body.data.token)
                tokenPrefs.saveLastAccount(username) // 保存最后使用账号
                body.data.user
            } else {
                error(body.message ?: "登录失败")
            }
        } else {
            error(extractApiMessage(resp) ?: "请求失败(${resp.code()})")
        }
    }

    suspend fun register(username: String, password: String): UserDto = withContext(Dispatchers.IO) {
        val resp = authApi.register(RegisterRequest(username, password))
        if (resp.isSuccessful) {
            val body = resp.body() ?: error("响应为空")
            if (body.code == 0 && body.data != null) {
                tokenPrefs.saveToken(body.data.token)
                tokenPrefs.saveLastAccount(username) // 保存最后使用账号
                body.data.user
            } else {
                error(body.message ?: "注册失败")
            }
        } else {
            error(extractApiMessage(resp) ?: "请求失败(${resp.code()})")
        }
    }

    suspend fun me(): UserDto = withContext(Dispatchers.IO) {
        val resp = userApi.me()
        if (resp.isSuccessful) {
            val body = resp.body() ?: error("响应为空")
            if (body.code == 0 && body.data != null) {
                body.data
            } else {
                error(body.message ?: "获取用户失败")
            }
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
        } catch (_: Exception) {
            null
        }
    }

    private fun ResponseBody?.readTextOrNull(): String? =
        try { this?.string() } catch (_: Exception) { null }
}
