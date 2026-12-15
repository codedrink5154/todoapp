package io.github.codedrink5154.todoapp.ui.screen

import android.content.ClipData
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.Person2
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.codedrink5154.todoapp.navigation.BackStack
import io.github.codedrink5154.todoapp.viewmodel.AuthViewModel

enum class EditableField {
    NAME, PASSWORD
}

@Composable
fun UserModify(
    innerPadding: PaddingValues,
    userName: String,
    account: String,
    changeName: (String, (Boolean) -> Unit) -> Unit,
    changePassword: (String, (Boolean) -> Unit) -> Unit, // 一个高阶函数，先接收一个字符串，再接受一个函数
) {

    // 表示编辑器是否开启
    var editing by rememberSaveable { mutableStateOf<EditableField?>(null) }

    when (val field = editing) {
        null -> Unit
        EditableField.NAME -> UserInfoEditDialog(
            title = "修改昵称",
            initialValue = userName,
            onDismiss = { editing = null },
            onConfirm = { newName, onResult ->
                changeName(newName.trim(), onResult)
            },
        )

        EditableField.PASSWORD -> UserInfoEditDialog(
            title = "修改密码",
            initialValue = "",
            maskInput = true,
            onDismiss = { editing = null },
            errorMessage = "密码修改失败",
            onConfirm = { newPassword, onResult ->
                changePassword(newPassword, onResult)
            },
        )
    }
    // 展示可编辑的条目
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(
                text = "当前账户:  $account",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        item {
            EditRow(
                title = "昵称",
                icon = Icons.Outlined.Person2,
                content = userName,
                onClick = { editing = EditableField.NAME })
        }
        item {
            EditRow(
                title = "密码",
                icon = Icons.Outlined.Password,
                content = "********",
                onClick = { editing = EditableField.PASSWORD })
        }
    }
}

// 编辑所用对话框
@Composable
fun UserInfoEditDialog(
    title: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String, (Boolean) -> Unit) -> Unit,
    maskInput: Boolean = false,
    errorMessage: String = "保存失败",
) {
    var text by rememberSaveable(initialValue) { mutableStateOf(initialValue) }
    var isError by rememberSaveable { mutableStateOf(false) }
    var isSaving by rememberSaveable { mutableStateOf(false) }

    Dialog(
        onDismissRequest = {
            if (!isSaving) onDismiss()
        },
    ) {
        Card(
            modifier = Modifier.wrapContentSize(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            )
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp, start = 16.dp, end = 16.dp)
                    .wrapContentSize(),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(12.dp))
                TextField(
                    value = text,
                    onValueChange = {
                        text = it
                        isError = false
                    },
                    isError = isError,
                    supportingText = {
                        if (isError)
                            Text(errorMessage)
                    },
                    enabled = !isSaving,
                    visualTransformation = if (maskInput) {
                        PasswordVisualTransformation('*')
                    } else {
                        VisualTransformation.None
                    },
                    singleLine = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                    ) {
                        Text("取消")
                    }
                    TextButton(
                        onClick = {
                            isSaving = true
                            onConfirm(text) { success ->
                                isSaving = false
                                if (success) {
                                    onDismiss()
                                } else {
                                    isError = true
                                }
                            }
                        },
                        enabled = text.isNotBlank() && !isSaving,
                    ) {
                        Text(if (isSaving) "保存中..." else "确定")
                    }
                }
            }
        }
    }
}

// 可编辑的条目
@Composable
fun EditRow(title: String, icon: ImageVector, content: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().wrapContentSize().clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    "",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = content,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Icon(Icons.Default.Edit, "", Modifier.size(16.dp))
            }
        }
    }
}
