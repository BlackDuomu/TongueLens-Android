package com.example.tonguediagnosisfrontend.net

import android.content.Context

class TokenPrefs(context: Context) {
    private val sp = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        sp.edit().putString("token", token).apply()
    }

    fun getToken(): String? = sp.getString("token", null)

    fun clear() {
        sp.edit().remove("token").apply()
    }
}
