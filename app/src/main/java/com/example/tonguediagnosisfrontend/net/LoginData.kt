package com.example.tonguediagnosisfrontend.net

data class LoginData(
    val token: String,
    val expireAt: Long,
    val user: UserDto
)
