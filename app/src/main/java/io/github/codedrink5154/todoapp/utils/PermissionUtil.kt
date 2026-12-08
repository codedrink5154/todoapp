package io.github.codedrink5154.todoapp.utils

import android.Manifest.permission.POST_NOTIFICATIONS
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat.checkSelfPermission

object NotificationPermission {
    /* 检查是否拥有权限 */
    /* 可以在任意位置调用 */
    fun hasPermission(context: Context): Boolean {
        return checkSelfPermission(
            context,
            POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /* 用于申请权限,可以在某个Composable中调用 */
    /* 其返回值表示权限申请是否成功 */
    @Composable
    fun rememberNotificationPermissionLauncher(
        // 回调，默认为空
        onResult: (Boolean) -> Unit = {},
    ): () -> Unit {
        // 定义launcher用于获取权限
        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = onResult,
        )

        return {
            launcher.launch(POST_NOTIFICATIONS)
        }
    }
}

object ExactAlarmPermission {
    /* 检查权限 */
    fun checkPermission(context: Context): Boolean {
        // 创建ALarmManager
        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    /* 跳转至权限设置页面 */
    fun intentToSetting(context: Context) {
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
        context.startActivity(intent)
    }
}
