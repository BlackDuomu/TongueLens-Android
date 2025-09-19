package com.example.tonguediagnosisfrontend.net

import android.content.Context

class TokenPrefs(context: Context) {
    private val sp = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        sp.edit().putString("token", token).apply()
    }

    fun getToken(): String? = sp.getString("token", null)

    // 新增：记住最后一次使用的账号（不保存密码）
    fun saveLastAccount(account: String) {
        sp.edit().putString("last_account", account).apply()
    }

    fun getLastAccount(): String? = sp.getString("last_account", null)

    fun clear() {
        sp.edit().remove("token").apply()
    }
}
