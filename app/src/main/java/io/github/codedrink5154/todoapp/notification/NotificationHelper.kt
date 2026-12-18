package io.github.codedrink5154.todoapp.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import io.github.codedrink5154.todoapp.MainActivity
import io.github.codedrink5154.todoapp.R

class NotificationHelper(
    private val context: Context
) {
    /* 创建通知管理器 */
    private val notificationManager = NotificationManagerCompat.from(context)

    /* 定义CHANNEL_ID和对应名称 */
    companion object {
        const val TASK_REMIND = "reminder"
        const val FOCUS_REMIND = "focus"

        val channels: List<Pair<String, String>> = listOf(
            TASK_REMIND to "任务提醒",
            FOCUS_REMIND to "专注计时"
        )
    }

    /* 创建并注册通知渠道 */
    fun createChannel() {

        // 取得NotificationManager
        val manager = context.getSystemService(
            NotificationManager::class.java
        )

        // 创建渠道
        channels.forEach { (id, name) ->
            val channel = NotificationChannel(
                id,
                name,
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }
    }

    /* 直接显示通知 */
    // 暂时先不区分不同通知的pendingIntent
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    @OptIn(ExperimentalMaterial3Api::class)
    fun showNotification(
        channelId: String,
        id: Int, // requestCode
        title: String,
        content: String,
        context: Context
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP

            putExtra("id", id)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            id, // requestCode
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context, channelId
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // 使用上方定义的notificationManager
        notificationManager.notify(channelId, id, notification)
    }
}
