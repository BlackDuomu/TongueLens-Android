package com.example.tonguediagnosisfrontend.feature.history

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.tonguediagnosisfrontend.feature.auth.AuthActivity
import com.example.tonguediagnosisfrontend.ui.theme.TonguediagnosisfrontendTheme
import com.example.tonguediagnosisfrontend.core.GlobalUserState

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
                Scaffold(
                    topBar = { CenterAlignedTopAppBar(title = { Text("历史记录") }) }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("这里显示历史记录（后续可实现）")
                    }
                }
            }
        }
    }
}