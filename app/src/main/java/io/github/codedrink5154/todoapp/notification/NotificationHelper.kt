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

    /* 定义CHANNEL_ID */
    companion object {
        const val CHANNEL_ID = "reminder"
    }

    /* 创建并注册通知渠道 */
    fun createChannel() {
        // 先检查API等级
        val channel = NotificationChannel(
            CHANNEL_ID,
            "任务提醒",
            NotificationManager.IMPORTANCE_HIGH
        )
        val manager = context.getSystemService(
            NotificationManager::class.java
        )
        manager.createNotificationChannel(channel)
        Log.d("Notification", "importance = ${channel.importance}")
    }

    /* 直接显示通知 */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    @ExperimentalMaterial3Api
    fun showNotification(
        id: Int,
        title: String,
        content: String,
        context: Context
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP

            putExtra("task_id", id)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context, CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // 使用上方定义的notificationManager
        notificationManager.notify(id, notification)
    }
}
