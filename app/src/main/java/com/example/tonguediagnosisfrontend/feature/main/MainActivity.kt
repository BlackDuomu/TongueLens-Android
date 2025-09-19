package com.example.tonguediagnosisfrontend.feature.main

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tonguediagnosisfrontend.feature.auth.AuthActivity
import com.example.tonguediagnosisfrontend.feature.history.HistoryActivity
import com.example.tonguediagnosisfrontend.feature.camera.CameraActivity
import com.example.tonguediagnosisfrontend.feature.profile.ProfileActivity
import com.example.tonguediagnosisfrontend.ui.theme.TonguediagnosisfrontendTheme
import com.example.tonguediagnosisfrontend.core.GlobalUserState

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 初始化全局用户状态（只执行一次）
        GlobalUserState.init(this)
        setContent {
            TonguediagnosisfrontendTheme {
                val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
                val authed by GlobalUserState.hasToken.collectAsState()
                val authOrProfileLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    // 如果登录 Activity 显式返回成功就刷新（全局 ViewModel 已设置，此处无需额外处理）
                    if (result.resultCode == Activity.RESULT_OK &&
                        (result.data?.getBooleanExtra("auth_ok", false) == true)
                    ) {
                        // no-op: GlobalUserState 已在 AuthViewModel 中更新
                    }
                }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text(text = "舌象检测") },
                            scrollBehavior = scrollBehavior,
                            actions = {
                                IconButton(onClick = {
                                    if (authed) {
                                        authOrProfileLauncher.launch(Intent(this@MainActivity, ProfileActivity::class.java))
                                    } else {
                                        authOrProfileLauncher.launch(Intent(this@MainActivity, AuthActivity::class.java))
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Outlined.AccountCircle,
                                        contentDescription = "头像",
                                        tint = if (authed)
                                            MaterialTheme.colorScheme.primary
                                        else
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        BottomAppBar {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                val ctx = LocalContext.current
                                Button(onClick = { ctx.startActivity(Intent(ctx, HistoryActivity::class.java)) }) {
                                    Text(text = "查看历史记录")
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    HomePage(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun HomePage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = { context.startActivity(Intent(context, CameraActivity::class.java)) },
            shape = CircleShape,
            modifier = Modifier.size(220.dp)
        ) {
            Text(
                text = "舌象拍摄",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewHomePage() {
    TonguediagnosisfrontendTheme {
        HomePage(Modifier.fillMaxSize())
    }
}
