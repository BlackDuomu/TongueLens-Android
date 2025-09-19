package com.example.tonguediagnosisfrontend.net

// 与后端登录返回保持一致：token, userId, username, role, expiresIn
// 不再包含嵌套的 user 对象，之前 user 为空是因为后端并未返回该结构

data class LoginData(
    val token: String,
    val userId: Long,
    val username: String,
    val role: String?,
    val expiresIn: Long
)
