package com.example.tonguediagnosisfrontend.feature.history

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.tonguediagnosisfrontend.feature.auth.AuthActivity
import com.example.tonguediagnosisfrontend.ui.theme.TonguediagnosisfrontendTheme
import com.example.tonguediagnosisfrontend.core.GlobalUserState
import java.io.File

class HistoryActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GlobalUserState.init(this)
        if (!GlobalUserState.hasToken.value) {
            startActivity(Intent(this, AuthActivity::class.java))
            finish(); return
        }
        enableEdgeToEdge()
        setContent {
            TonguediagnosisfrontendTheme {
                val vm: HistoryViewModel = viewModel()
                val ui by vm.ui.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) { vm.load() }
                Scaffold(
                    topBar = { CenterAlignedTopAppBar(title = { Text("历史记录") }) }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                    ) {
                        when {
                            ui.loading -> {
                                CircularProgressIndicator(Modifier.align(Alignment.Center))
                            }
                            ui.error != null -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(ui.error ?: "加载失败", color = MaterialTheme.colorScheme.error)
                                    Spacer(Modifier.height(8.dp))
                                    Button(onClick = { vm.load() }) { Text("重试") }
                                }
                            }
                            else -> {
                                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    items(ui.reports) { r ->
                                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                            Column(Modifier.padding(12.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("体质：${r.bodyType}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                                                    Spacer(Modifier.weight(1f))
                                                    Text(r.createdAt.replace('T',' ').take(19), style = MaterialTheme.typography.bodySmall)
                                                }
                                                // Prefer local original tongue photo if available; fall back to remote
                                                val local = ui.localPaths[r.tongueImageId]
                                                val remote = ui.imageUrls[r.tongueImageId]
                                                val model: Any? = when {
                                                    !local.isNullOrBlank() -> File(local)
                                                    !remote.isNullOrBlank() -> remote
                                                    else -> null
                                                }
                                                if (model != null) {
                                                    Spacer(Modifier.height(8.dp))
                                                    Text("原图", style = MaterialTheme.typography.labelMedium)
                                                    Spacer(Modifier.height(4.dp))
                                                    AsyncImage(
                                                        model = model,
                                                        contentDescription = "原始舌像",
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(160.dp),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                }
                                                // Show heatmap if available
                                                if (!r.heatmapUrl.isNullOrBlank()) {
                                                    Spacer(Modifier.height(8.dp))
                                                    Text("热区图", style = MaterialTheme.typography.labelMedium)
                                                    Spacer(Modifier.height(4.dp))
                                                    AsyncImage(
                                                        model = r.heatmapUrl,
                                                        contentDescription = "热区",
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(120.dp),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text("建议：" + (if (r.suggestions.isNotEmpty()) r.suggestions.joinToString("；") else "暂无"), style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}