package com.example.tonguediagnosisfrontend.feature.profile

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tonguediagnosisfrontend.core.GlobalUserState
import com.example.tonguediagnosisfrontend.net.TokenPrefs
import com.example.tonguediagnosisfrontend.ui.theme.TonguediagnosisfrontendTheme

/** 个人中心：展示当前用户名（若已登录），提供退出登录。 */
class ProfileActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 确保全局已初始化（幂等）
        GlobalUserState.init(this)
        setContent {
            TonguediagnosisfrontendTheme {
                val user by GlobalUserState.user.collectAsState()
                val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
                val lastAccount = remember { TokenPrefs(this).getLastAccount() }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text(text = "个人中心") },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(imageVector = Icons.Outlined.ArrowBack, contentDescription = "返回")
                                }
                            },
                            scrollBehavior = scrollBehavior
                        )
                    }
                ) { inner ->
                    ProfilePage(
                        modifier = Modifier
                            .padding(inner)
                            .fillMaxSize(),
                        account = user?.username ?: lastAccount,
                        onLogout = {
                            GlobalUserState.logout(this)
                            setResult(Activity.RESULT_OK)
                            finish()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfilePage(modifier: Modifier = Modifier, account: String?, onLogout: () -> Unit) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Text(text = "账号", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            text = account ?: "（未登录）",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = account != null,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Text(text = "退出登录", color = MaterialTheme.colorScheme.onErrorContainer)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewProfile() {
    TonguediagnosisfrontendTheme {
        ProfilePage(Modifier.fillMaxSize(), account = "demo_user") {}
    }
}
