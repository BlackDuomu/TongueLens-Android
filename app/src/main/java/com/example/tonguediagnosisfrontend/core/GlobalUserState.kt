package com.example.tonguediagnosisfrontend.core

import android.content.Context
import com.example.tonguediagnosisfrontend.net.TokenPrefs
import com.example.tonguediagnosisfrontend.net.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 全局用户 / 认证状态（进程级）。
 * 只负责内存中的用户信息与是否有 token。token 本身仍由 TokenPrefs 管理。
 */
object GlobalUserState {
    private var initialized = false
    private lateinit var appContext: Context

    private val _hasToken = MutableStateFlow(false)
    val hasToken: StateFlow<Boolean> = _hasToken

    private val _user = MutableStateFlow<UserDto?>(null)
    val user: StateFlow<UserDto?> = _user

    /** 仅初始化一次，可在任意 Activity 的 onCreate 里调用（建议在 MainActivity）。 */
    fun init(context: Context) {
        if (initialized) return
        appContext = context.applicationContext
        _hasToken.value = TokenPrefs(appContext).getToken() != null
        initialized = true
    }

    // 再次强制 userDto 为非空：调用处（登录/注册成功）保证创建 UserDto
    fun setLoggedIn(userDto: UserDto, context: Context? = null) {
        context?.let { if (!initialized) init(it) }
        _hasToken.value = true
        _user.value = userDto
    }

    fun logout(context: Context? = null) {
        val ctx = context?.applicationContext ?: appContext
        TokenPrefs(ctx).clear()
        _hasToken.value = false
        _user.value = null
    }
}
