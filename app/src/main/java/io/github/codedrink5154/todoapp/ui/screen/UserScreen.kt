package io.github.codedrink5154.todoapp.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.github.codedrink5154.todoapp.navigation.About
import io.github.codedrink5154.todoapp.navigation.Auth
import io.github.codedrink5154.todoapp.navigation.BackStack
import io.github.codedrink5154.todoapp.navigation.Setting
import io.github.codedrink5154.todoapp.navigation.UserModify
import io.github.codedrink5154.todoapp.ui.components.ButtonField


@Composable
fun UserScreen(innerPadding: PaddingValues, onLogout: () -> Unit, userName: String, accountName: String) {
    val context = LocalContext.current
    var dialogOpen by rememberSaveable { mutableStateOf(false) }

    if (dialogOpen) {
        LogoutConfrimDialog(
            onDismiss = { dialogOpen = false },
            onConfirm = { onLogout(); BackStack.switchTab(Auth) }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UserInfoCard(userName, accountName)
        ButtonField(
            icon = Icons.Default.Edit,
            title = "修改资料",
            fontColor = MaterialTheme.colorScheme.onSurface,
            onClick = { BackStack.push(UserModify) }
        )
        ButtonField(
            icon = Icons.AutoMirrored.Outlined.Logout,
            title = "退出登录",
            fontColor = MaterialTheme.colorScheme.onSurface,
            onClick = {
                dialogOpen = true
            }
        )
        Spacer(Modifier.height(12.dp))
        ButtonField(
            icon = Icons.Outlined.Info,
            title = "关于",
            fontColor = MaterialTheme.colorScheme.onSurface,
            onClick = { BackStack.push(About) }
        )
        ButtonField(
            icon = Icons.Outlined.Settings,
            title = "设置",
            fontColor = MaterialTheme.colorScheme.onSurface,
            onClick = { BackStack.push(Setting) }
        )
    }
}

@Composable
fun LogoutConfrimDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
    ) {
        Card {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "确定要退出登录吗？",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "这不会影响你已经设置过的提醒。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        )
                    ) {
                        Text(
                            text = "取消",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        )
                    ) {
                        Text(
                            text = "确定",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UserInfoCard(userName: String, accountName: String) {
    val quotes = listOf(
        "今天又是自律的一天！",
        "今日事，今日毕！",
        "你的任务完成了吗？",
    )

    OutlinedCard(
        modifier = Modifier.wrapContentSize().fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(18.dp))
            Icon(Icons.Default.AccountCircle, "头像", modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(10.dp))
            Text(
                text = userName,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "@".plus(accountName),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = quotes.random(),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(18.dp))
        }
    }
}
