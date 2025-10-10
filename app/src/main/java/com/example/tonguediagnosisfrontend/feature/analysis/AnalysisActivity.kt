package com.example.tonguediagnosisfrontend.feature.analysis

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tonguediagnosisfrontend.ui.theme.TonguediagnosisfrontendTheme
import android.content.Intent
import com.example.tonguediagnosisfrontend.R
import com.example.tonguediagnosisfrontend.feature.auth.AuthActivity
import com.example.tonguediagnosisfrontend.core.GlobalUserState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

class AnalysisActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GlobalUserState.init(this)
        if (!GlobalUserState.hasToken.value) {
            startActivity(Intent(this, AuthActivity::class.java))
            finish(); return
        }
        val path = intent.getStringExtra(EXTRA_IMAGE_PATH)
        setContent {
            TonguediagnosisfrontendTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val vm: AnalysisViewModel = viewModel()
                    val ui by vm.ui.collectAsStateWithLifecycle()
                    LaunchedEffect(path) {
                        if (!path.isNullOrBlank()) vm.analyzeFrom(path)
                    }
                    AnalysisScreen(imagePath = path, ui = ui, onRetry = {
                        if (!path.isNullOrBlank()) vm.analyzeFrom(path)
                    })
                }
            }
        }
    }

    companion object {
        const val EXTRA_IMAGE_PATH = "image_path"
    }
}

@Composable
private fun AnalysisScreen(imagePath: String?, ui: AnalysisUiState, onRetry: () -> Unit) {
    val context = LocalContext.current
    val reqWidth = context.resources.displayMetrics.widthPixels

    var bitmap by remember(imagePath) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(imagePath) {
        bitmap = if (imagePath != null) {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(imagePath, opts)
            opts.inSampleSize = calculateInSampleSize(opts, reqWidth, reqWidth)
            opts.inJustDecodeBounds = false
            BitmapFactory.decodeFile(imagePath, opts)
        } else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            contentAlignment = Alignment.Center
        ) {
            val bmp = bitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = context.getString(R.string.analysis_image_desc),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(text = context.getString(R.string.analysis_no_image))
            }
        }

        Spacer(Modifier.height(12.dp))

        when {
            ui.loading -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(text = ui.step ?: "正在处理…")
                }
            }
            ui.error != null -> {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(text = ui.error ?: "分析失败", color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onRetry) { Text("重试分析") }
                }
            }
            ui.report != null -> {
                val report = ui.report
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text("体质倾向：${report.bodyType}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("置信度：${"%.1f".format(report.confidence * 100)}%", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    if (report.suggestions.isNotEmpty()) {
                        Text("健康建议：", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        report.suggestions.forEach { s ->
                            Text("• $s", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (!report.heatmapUrl.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text("可解释性热区：", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        AsyncImage(
                            model = report.heatmapUrl,
                            contentDescription = "热区图",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    if (!report.pdfUrl.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            val uri = Uri.parse(report.pdfUrl)
                            val i = Intent(Intent.ACTION_VIEW, uri)
                            context.startActivity(i)
                        }) { Text("查看/导出 PDF") }
                    }
                }
            }
        }
    }
}

private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
    val height = options.outHeight
    val width = options.outWidth
    var inSampleSize = 1
    if (height > reqHeight || width > reqWidth) {
        val halfHeight = height / 2
        val halfWidth = width / 2
        while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
            inSampleSize *= 2
        }
    }
    return inSampleSize
}
