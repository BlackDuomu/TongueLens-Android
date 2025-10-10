package com.example.tonguediagnosisfrontend.feature.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tonguediagnosisfrontend.net.Apis
import com.example.tonguediagnosisfrontend.net.AuthApi
import com.example.tonguediagnosisfrontend.net.AuthInterceptor
import com.example.tonguediagnosisfrontend.net.TokenPrefs
import com.example.tonguediagnosisfrontend.net.UserDto
import com.example.tonguediagnosisfrontend.repo.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.tonguediagnosisfrontend.core.GlobalUserState

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val user: UserDto? = null
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val baseUrl = Apis.BASE_URL
    private val tokenPrefs = TokenPrefs(app)

    private val client by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor { tokenPrefs.getToken() })
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    private val repo = AuthRepository(authApi, tokenPrefs)

    private val _ui = MutableStateFlow(AuthUiState())
    val ui = _ui.asStateFlow()

    val lastAccount: String? get() = tokenPrefs.getLastAccount()

    fun login(username: String, password: String, onSuccess: () -> Unit = {}) {
        _ui.value = _ui.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val user = repo.login(username, password)
                GlobalUserState.setLoggedIn(user, getApplication())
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
                // Step1: register (no data returned per API.md)
                repo.register(username, password)
                // Step2: auto login to fetch token and user
                val user = repo.login(username, password)
                GlobalUserState.setLoggedIn(user, getApplication())
                _ui.value = AuthUiState(loading = false, user = user)
                onSuccess()
            } catch (e: Throwable) {
                _ui.value = AuthUiState(loading = false, error = e.message)
            }
        }
    }

    fun anonymous(onSuccess: () -> Unit = {}) {
        _ui.value = _ui.value.copy(loading = true, error = null)
        viewModelScope.launch {
            try {
                val user = repo.anonymous()
                GlobalUserState.setLoggedIn(user, getApplication())
                _ui.value = AuthUiState(loading = false, user = user)
                onSuccess()
            } catch (e: Throwable) {
                _ui.value = AuthUiState(loading = false, error = e.message)
            }
        }
    }

    fun logout() {
        repo.clearToken()
        GlobalUserState.logout(getApplication())
        _ui.value = AuthUiState()
    }

    fun clearError() {
        _ui.value = _ui.value.copy(error = null)
    }
}
