package com.example.tonguediagnosisfrontend

import android.app.Activity
import android.content.Intent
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tonguediagnosisfrontend.auth.AuthViewModel
import com.example.tonguediagnosisfrontend.ui.theme.TonguediagnosisfrontendTheme

class AuthActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TonguediagnosisfrontendTheme {
                val vm: AuthViewModel = viewModel()
                val ui by vm.ui.collectAsStateWithLifecycle()

                var isLogin by remember { mutableStateOf(true) }
                var tempError by remember { mutableStateOf<String?>(null) }

                val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text(text = if (isLogin) "登录" else "注册") },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        imageVector = Icons.Outlined.ArrowBack,
                                        contentDescription = "返回"
                                    )
                                }
                            },
                            scrollBehavior = scrollBehavior
                        )
                    }
                ) { innerPadding ->
                    AuthPage(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                        isLogin = isLogin,
                        loading = ui.loading,
                        errorText = ui.error ?: tempError,
                        onToggle = {
                            tempError = null
                            isLogin = !isLogin
                        },
                        onSubmit = { account, password, confirm ->
                            tempError = null
                            if (isLogin) {
                                vm.login(account, password) {
                                    setResult(Activity.RESULT_OK, Intent().putExtra("auth_ok", true))
                                    finish()
                                }
                            } else {
                                if (password != confirm) {
                                    tempError = "两次输入的密码不一致"
                                    return@AuthPage
                                }
                                vm.register(account, password) {
                                    setResult(Activity.RESULT_OK, Intent().putExtra("auth_ok", true))
                                    finish()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthPage(
    modifier: Modifier = Modifier,
    isLogin: Boolean,
    loading: Boolean,
    errorText: String?,
    onToggle: () -> Unit,
    onSubmit: (account: String, password: String, confirm: String?) -> Unit
) {
    var account by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var agreed by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current

    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            if (isLogin) "请输入账号与密码" else "请填写注册信息",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = account,
            onValueChange = { account = it },
            label = { Text("账号") },
            singleLine = true,
            enabled = !loading
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("密码") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            enabled = !loading
        )

        if (!isLogin) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = confirm,
                onValueChange = { confirm = it },
                label = { Text("确认密码") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                enabled = !loading
            )
        }

        // 免责协议勾选与跳转
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = agreed,
                onCheckedChange = { agreed = it },
                enabled = !loading
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "我已阅读并同意",
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(
                onClick = {
                    context.startActivity(Intent(context, DisclaimerActivity::class.java))
                },
                enabled = !loading
            ) {
                Text("《免责协议》")
            }
        }

        if (!errorText.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(text = errorText, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { onSubmit(account, password, if (isLogin) null else confirm) },
            enabled = !loading && agreed
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(if (isLogin) "登录" else "注册")
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onToggle, enabled = !loading) {
            Text(if (isLogin) "没有账号？去注册" else "已有账号？去登录")
        }
    }
}
