package com.example.tonguediagnosisfrontend.feature.disclaimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tonguediagnosisfrontend.net.ApiResponse
import com.example.tonguediagnosisfrontend.net.Apis
import com.example.tonguediagnosisfrontend.net.ComplianceApi
import com.example.tonguediagnosisfrontend.ui.theme.TonguediagnosisfrontendTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class DisclaimerActivity : ComponentActivity() {
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(Apis.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    private val complianceApi by lazy { retrofit.create(ComplianceApi::class.java) }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TonguediagnosisfrontendTheme {
                var loading by remember { mutableStateOf(true) }
                var error by remember { mutableStateOf<String?>(null) }
                var text by remember { mutableStateOf("") }
                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    loading = true
                    error = null
                    try {
                        val t = fetchDisclaimer()
                        text = t
                    } catch (e: Throwable) {
                        error = e.message ?: "加载失败"
                    } finally {
                        loading = false
                    }
                }

                val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text("免责协议") },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(Icons.Outlined.ArrowBack, contentDescription = "返回")
                                }
                            },
                            scrollBehavior = scrollBehavior
                        )
                    }
                ) { inner ->
                    Box(
                        Modifier.Companion
                            .padding(inner)
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        when {
                            loading -> {
                                CircularProgressIndicator(Modifier.Companion.align(Alignment.Companion.Center))
                            }

                            error != null -> {
                                Column(
                                    modifier = Modifier.Companion.align(Alignment.Companion.Center),
                                    horizontalAlignment = Alignment.Companion.CenterHorizontally
                                ) {
                                    Text(
                                        error ?: "加载失败",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(Modifier.Companion.height(12.dp))
                                    Button(onClick = {
                                        scope.launch {
                                            loading = true
                                            error = null
                                            text = ""
                                            try {
                                                val t = fetchDisclaimer()
                                                text = t
                                            } catch (e: Throwable) {
                                                error = e.message ?: "加载失败"
                                            } finally {
                                                loading = false
                                            }
                                        }
                                    }) {
                                        Text("重试")
                                    }
                                }
                            }

                            else -> {
                                Column(
                                    modifier = Modifier.Companion
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    Text(
                                        text = text.ifBlank { "（无内容）" },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun fetchDisclaimer(): String = withContext(Dispatchers.IO) {
        val resp = complianceApi.disclaimer()
        if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code()}")
        val body: ApiResponse<String> = resp.body() ?: throw IllegalStateException("响应为空")
        if (body.code != 0) throw IllegalStateException(body.message ?: "请求失败")
        body.data ?: "(无内容)"
    }
}