package io.github.codedrink5154.todoapp.ui.screen

import android.Manifest
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.codedrink5154.todoapp.navigation.About
import io.github.codedrink5154.todoapp.navigation.Auth
import io.github.codedrink5154.todoapp.navigation.BackStack
import io.github.codedrink5154.todoapp.navigation.BottomNavBar
import io.github.codedrink5154.todoapp.navigation.Focus
import io.github.codedrink5154.todoapp.navigation.Setting
import io.github.codedrink5154.todoapp.navigation.TodoList
import io.github.codedrink5154.todoapp.navigation.UserModify
import io.github.codedrink5154.todoapp.navigation.UserPage
import io.github.codedrink5154.todoapp.ui.components.PermissionDialog
import io.github.codedrink5154.todoapp.utils.ExactAlarmPermission
import io.github.codedrink5154.todoapp.utils.NotificationPermission
import io.github.codedrink5154.todoapp.viewmodel.AppViewModel
import io.github.codedrink5154.todoapp.viewmodel.TodoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(appViewModel: AppViewModel) {
    val isRestoringSession by appViewModel.isRestoringSession.collectAsStateWithLifecycle()
    val currentUser by appViewModel.currentUser.collectAsStateWithLifecycle()
    val context = LocalContext.current

    /* 恢复会话时不显示内容，防止闪屏 */
    if (isRestoringSession) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    /* 初始化返回栈 */
    BackStack.stack = rememberNavBackStack(
        if (currentUser == null) Auth else TodoList
    )

    /* 保存权限请求函数 */
    val requestNotificationPermission =
        NotificationPermission.rememberNotificationPermissionLauncher()

    // EA stands for Exact Alarm; 这个是请求精确闹钟权限的弹窗
    var permissionDialogEAOpen by rememberSaveable { mutableStateOf(false) }
    // N stands for Notification; 这个是请求通知权限的弹窗
    var permissionDialogNOpen by rememberSaveable { mutableStateOf(false) }

    // 用户登录触发
    LaunchedEffect(currentUser != null) {
        // 检查用户是否登录，以及是否拥有权限
        if (currentUser != null) {
            if (!NotificationPermission.hasPermission(context)) {
                permissionDialogNOpen = true
            }
        }
        if (currentUser != null && !ExactAlarmPermission.checkPermission(context)) {
            permissionDialogEAOpen = true
        }
    }

    if (permissionDialogNOpen) {
        PermissionDialog(
            title = "通知",
            description = "该权限用于创建定时通知，以便在任务截止前提醒您，如果不授予的话，通知功能会失效...",
            onConfirm = { requestNotificationPermission(); permissionDialogNOpen = false },
            onDismissRequest = { permissionDialogNOpen = false }
        )
    }

    if (permissionDialogEAOpen) {
        PermissionDialog(
            title = "精确闹钟",
            description = "该权限用于创建定时通知，以便在任务截止前提醒您，如果不授予的话，通知功能会失效...\n点击授权后需要您自行在列表中找到AutoGTD并授予权限，这是系统要求，我也没办法...",
            onConfirm = { ExactAlarmPermission.intentToSetting(context); permissionDialogEAOpen = false },
            onDismissRequest = { permissionDialogEAOpen = false }
        )
    }

    val currentTab = BackStack.getCurrent()

    Scaffold(
        topBar = {
            when (currentTab) {
                UserModify -> BackTopBar("修改资料")
                About -> BackTopBar("关于")
                Setting -> BackTopBar("设置")
                else ->
                    TopAppBar(
                        title = {
                            Text(
                                text = "AutoGTD",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        },
                        modifier = Modifier.height(90.dp)
                    )
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = currentTab != null && currentTab != Auth && BackStack.getLength() <= 1,
                enter = fadeIn(spring()),
                exit = fadeOut(spring()),
            ) {
                if (currentTab != null)
                    BottomNavBar(currentTab)
            }
        },
    ) { innerPadding ->
        val animationDuration = 260
        NavDisplay(
            backStack = BackStack.stack,
            onBack = { BackStack.goBack() },
            transitionSpec = {
                fadeIn(animationSpec = tween(animationDuration)) togetherWith fadeOut(
                    animationSpec = tween(
                        animationDuration
                    )
                )
            },
            popTransitionSpec = {
                fadeIn(animationSpec = tween(animationDuration)) togetherWith fadeOut(
                    animationSpec = tween(
                        animationDuration
                    )
                )
            },
            entryProvider = entryProvider {
                entry<Auth> {
                    AuthScreen(
                        innerPadding,
                        onLoginSuccess = { user ->
                            appViewModel.setCurrentUser(user)
                            BackStack.switchTab(TodoList)
                        })
                }
                entry<TodoList> {
                    TodoListScreen(innerPadding, appViewModel)
                }
                entry<Focus> {
                    val user by appViewModel.currentUser.collectAsStateWithLifecycle()
                    FocusScreen(
                        innerPadding,
                        userId = user?.id ?: 0
                    )
                }
                entry<UserPage> {
                    val user by appViewModel.currentUser.collectAsStateWithLifecycle()
                    UserScreen(
                        innerPadding,
                        onLogout = { appViewModel.logout() },
                        userName = user?.username ?: "无",
                        accountName = user?.accountName ?: "UnknownUser",
                    )
                }
                entry<UserModify> {
                    val user by appViewModel.currentUser.collectAsStateWithLifecycle()
                    UserModify(
                        innerPadding,
                        userName = user?.username ?: "无",
                        account = user?.accountName ?: "没有获取的账户名称",
                        changeName = { newName, onResult ->
                            appViewModel.updateName(newName, onResult)
                        },
                        changePassword = { newPassword, onResult ->
                            // onConfirm调用changePassword
                            // changePassword调用updatePassword
                            // 这就是回调地狱吗😨
                            appViewModel.updatePassword(newPassword, onResult)
                        }
                    )
                }
                entry<About> {
                    AboutScreen(innerPadding)
                }
                entry<Setting> {
                    SettingScreen(innerPadding)
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackTopBar(text: String) {
    TopAppBar(
        modifier = Modifier.height(90.dp).padding(horizontal = 8.dp),
        title = {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        },
        navigationIcon = {
            Box(
                modifier = Modifier.width(28.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                IconButton(onClick = { BackStack.goBack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回",
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        },
    )
}
