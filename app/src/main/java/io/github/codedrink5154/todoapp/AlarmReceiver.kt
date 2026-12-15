package io.github.codedrink5154.todoapp

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.annotation.RequiresPermission
import androidx.compose.material3.ExperimentalMaterial3Api
import io.github.codedrink5154.todoapp.notification.NotificationHelper
import io.github.codedrink5154.todoapp.utils.NotificationPermission

@ExperimentalMaterial3Api
class AlarmReceiver : BroadcastReceiver() {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onReceive(context: Context, intent: Intent) {
        //检查通知权限
        if (!NotificationPermission.hasPermission(context)) return
        // 接收任务Id
        val taskId = intent.getIntExtra("task_id", 1)
        // 接收任务标题
        val taskTitle = intent.getStringExtra("task_title")
        // 接收任务截止时间
        val taskDeadlin = intent.getStringExtra("task_deadline")

        NotificationHelper(context).showNotification(
            channelId = NotificationHelper.TASK_REMIND,
            id = taskId,
            title = taskTitle ?: "您有一个任务即将到期",
            content = if (taskDeadlin != null) "任务将于${taskDeadlin}截止" else "您有任务需要处理",
            context = context,
        )
    }
}
