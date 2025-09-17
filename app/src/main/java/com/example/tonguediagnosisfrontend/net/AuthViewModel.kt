package com.example.tonguediagnosisfrontend.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tonguediagnosisfrontend.net.*
import com.example.tonguediagnosisfrontend.repo.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val user: UserDto? = null
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val baseUrl = "http://10.0.2.2:8080/api/" // 按需替换为你的后端地址

    private val tokenPrefs = TokenPrefs(app)

    private val client by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor { tokenPrefs.getToken() })
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }).build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val authApi = retrofit.create(AuthApi::class.java)
    private val userApi = retrofit.create(UserApi::class.java)
    private val repo = AuthRepository(authApi, userApi, tokenPrefs)

    private val _ui = MutableStateFlow(AuthUiState())
    val ui = _ui.asStateFlow()

    fun login(username: String, password: String, onSuccess: () -> Unit = {}) {
        _ui.value = _ui.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val user = repo.login(username, password)
                _ui.value = AuthUiState(loading = false, user = user)
                onSuccess()
            } catch (e: Throwable) {
                _ui.value = AuthUiState(loading = false, error = e.message)
            }
        }
    }

    fun register(username: String, password: String, onSuccess: () -> Unit = {}) {
        _ui.value = _ui.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val user = repo.register(username, password)
                _ui.value = AuthUiState(loading = false, user = user)
                onSuccess()
            } catch (e: Throwable) {
                _ui.value = AuthUiState(loading = false, error = e.message)
            }
        }
    }
}
