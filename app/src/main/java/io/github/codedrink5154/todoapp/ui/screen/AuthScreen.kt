package io.github.codedrink5154.todoapp.ui.screen

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.codedrink5154.todoapp.data.local.DatabaseProvider
import io.github.codedrink5154.todoapp.data.repository.UserRepository
import io.github.codedrink5154.todoapp.navigation.BackStack
import io.github.codedrink5154.todoapp.navigation.TodoList
import io.github.codedrink5154.todoapp.viewmodel.AuthViewModel
import io.github.codedrink5154.todoapp.viewmodel.ViewModelFactory

@Composable
fun AuthScreen(innerPadding: PaddingValues, onLoginSuccess: (String) -> Unit) {
    // 获取context
    val context = LocalContext.current

    // 创建数据库
    val database = remember {
        DatabaseProvider.getDatabase(context)
    }
    // 创建Repository
    val repository = remember {
        UserRepository(database.userDao())
    }
    // 创建Factory
    val factory = remember {
        ViewModelFactory(repository)
    }
    // 创建viewModel,以工厂模式创建
    val viewModel: AuthViewModel = viewModel(factory = factory)

    val isRegister by viewModel.isRegister.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    val userName by viewModel.name.collectAsStateWithLifecycle()
    val password by viewModel.password.collectAsStateWithLifecycle()
    val repeatPassword by viewModel.repeatPassword.collectAsStateWithLifecycle()

    // 收集登录和注册状态
    val loginSuccess by viewModel.loginSuccess.collectAsStateWithLifecycle()
    val registerSuccess by viewModel.registerSuccess.collectAsStateWithLifecycle()

    // 观察登录结果，因为结果的返回是异步的
    LaunchedEffect(loginSuccess) {
        if (loginSuccess == true) {
            viewModel.updatePassword("")
            onLoginSuccess(userName.trim())
            BackStack.switchTab(TodoList)
            Toast.makeText(context, "登录成功", Toast.LENGTH_SHORT).show()
        } else if (loginSuccess == false) {
            Toast.makeText(context, "账户名称或密码错误", Toast.LENGTH_SHORT)
                .show()
            viewModel.updatePassword("")
        }
        viewModel.clearSuccessState()
    }
    // 观察注册结果
    LaunchedEffect(registerSuccess) {
        if (registerSuccess == true) {
            Toast.makeText(context, "注册成功!", Toast.LENGTH_SHORT).show()
            viewModel.switchRegisterState()
        } else if (registerSuccess == false) {
            Toast.makeText(context, "该用户已存在,注册失败!", Toast.LENGTH_SHORT).show()
            viewModel.updateName("")
            viewModel.updatePassword("")
            viewModel.updateRepeatPassword("")
        }
        viewModel.clearSuccessState()
    }

    Column(
        // 防止输入法挡住输入框
        modifier = Modifier.fillMaxSize().imePadding().padding(innerPadding).padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!isRegister) {
                        Text(
                            text = "登录",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "登录已有账号",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    } else {
                        Text(
                            text = "注册",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "创建新账号",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    // 输入账户名称
                    OutlinedTextField(
                        enabled = !isLoading,
                        value = userName,
                        onValueChange = { viewModel.updateName(it) },
                        label = { Text("账户") },
                        placeholder = { Text("输入用户名") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            hintLocales = LocaleList("en-US"),
                            keyboardType = KeyboardType.Email
                        )
                    )
                    // 输入密码
                    OutlinedTextField(
                        enabled = !isLoading,
                        value = password,
                        onValueChange = { viewModel.updatePassword(it) },
                        label = { Text("密码") },
                        placeholder = { Text("输入密码") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation('*'),
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            hintLocales = LocaleList("en-US"),
                            keyboardType = KeyboardType.Ascii
                        )
                    )

                    if (!isRegister) {
                        // 登录按钮
                        Button(
                            onClick = {
                                viewModel.tryLogin(userName, password)
                            },
                            enabled = userName.isNotBlank() && password.isNotBlank() && !isLoading,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "登录",
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "没有账户？你可以",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                modifier =
                                    Modifier.clickable(onClick = { if (!isLoading) viewModel.switchRegisterState() }),
                                text = "注册",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    } else {
                        // 如果是注册页面的话
                        OutlinedTextField(
                            enabled = !isLoading,
                            value = repeatPassword,
                            onValueChange = { viewModel.updateRepeatPassword(it) },
                            label = { Text("重复密码") },
                            placeholder = { Text("请重复密码") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation('*'),
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                hintLocales = LocaleList("en-US"),
                                keyboardType = KeyboardType.Ascii
                            )
                        )
                        if (repeatPassword.isNotBlank() && password != repeatPassword) {
                            Text(
                                text = "两次输入的密码不一致",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        Button(
                            onClick = {
                                viewModel.registerNewAccount(userName, password)
                            },
                            enabled =
                                userName.isNotBlank() &&
                                        password.isNotBlank() &&
                                        repeatPassword.isNotBlank() &&
                                        password == repeatPassword &&
                                        !isLoading,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("注册") }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "已有账户？",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                modifier =
                                    Modifier.clickable(
                                        onClick = { if (!isLoading) viewModel.switchRegisterState() }
                                    ),
                                text = "登录",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}
