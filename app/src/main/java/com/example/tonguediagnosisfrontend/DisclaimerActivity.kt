package com.example.tonguediagnosisfrontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tonguediagnosisfrontend.ui.theme.TonguediagnosisfrontendTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.tonguediagnosisfrontend.net.Apis
import com.example.tonguediagnosisfrontend.net.ComplianceApi
import com.example.tonguediagnosisfrontend.net.ApiResponse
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
                        Modifier
                            .padding(inner)
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        when {
                            loading -> {
                                CircularProgressIndicator(Modifier.align(Alignment.Center))
                            }
                            error != null -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(error ?: "加载失败", color = MaterialTheme.colorScheme.error)
                                    Spacer(Modifier.height(12.dp))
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
                                    modifier = Modifier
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