package com.example.tonguediagnosisfrontend.feature.analysis

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.tonguediagnosisfrontend.ui.theme.TonguediagnosisfrontendTheme
import android.content.Intent
import com.example.tonguediagnosisfrontend.R
import com.example.tonguediagnosisfrontend.feature.auth.AuthActivity
import com.example.tonguediagnosisfrontend.net.TokenPrefs

class AnalysisActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 鉴权：未登录直接跳转登录界面
        if (!isLoggedIn()) {
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
            return
        }
        val path = intent.getStringExtra(EXTRA_IMAGE_PATH)
        setContent {
            TonguediagnosisfrontendTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AnalysisScreen(imagePath = path)
                }
            }
        }
    }

    private fun isLoggedIn(): Boolean = TokenPrefs(this).getToken() != null

    companion object {
        const val EXTRA_IMAGE_PATH = "image_path"
    }
}

@Composable
private fun AnalysisScreen(imagePath: String?) {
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
                .weight(1f),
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

        val scroll = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scroll)
                .padding(top = 12.dp)
        ) {
            val text = if (imagePath != null) {
                context.getString(R.string.analysis_result, imagePath)
            } else context.getString(R.string.analysis_no_image)
            Text(text = text, style = MaterialTheme.typography.bodyLarge)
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
