package io.github.codedrink5154.todoapp.utils

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.material3.ExperimentalMaterial3Api
import io.github.codedrink5154.todoapp.AlarmReceiver
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/* 根据任务状态调整定时通知,在大部分情况下，应该直接调用此函数而不是下方的函数  */
@ExperimentalMaterial3Api
fun syncAlarmWithTask(context: Context, task: TaskEntity) {
    // 任务还未完成
    if (!task.done) {
        val triggerTime = transformRemindTime(task.remind, task.deadline)
        if (triggerTime != null) {
            createNotificationAlarm(context, task)
        } else {
            cancelNotificationAlarm(context, task)
        }
    } else {
        cancelNotificationAlarm(context, task)
    }
}

/* 创建定时通知任务 */
@SuppressLint("ServiceCast", "ScheduleExactAlarm")
@ExperimentalMaterial3Api
fun createNotificationAlarm(context: Context, task: TaskEntity) {
    val taskId = task.id
    val taskTitle = task.title
    val taskDeadline =
        if (task.deadline != null) Instant.ofEpochMilli(task.deadline).atZone(ZoneId.systemDefault()).toLocalTime()
            .format(
                DateTimeFormatter.ofPattern("HH:mm")
            ) else null
    val triggerTime = transformRemindTime(task.remind, task.deadline)
    if (triggerTime != null) {
        // 创建ALarmManager
        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        // 检查是否拥有权限，防止崩溃
        if (!alarmManager.canScheduleExactAlarms()) {
            Toast.makeText(context, "没有精确闹钟权限，无法创建通知！", Toast.LENGTH_SHORT).show()
            cancelNotificationAlarm(context, task)
            return
        }

        // 创建一个Intent，以及要发送的数据
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("task_id", taskId)
            putExtra("task_title", taskTitle)
            putExtra("task_deadline", taskDeadline)
        }

        // 封装PendingIntent
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 设置定时任务
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent,
        )
    }
}

/* 删除定时通知 */
// 需要外部传入需要取消的任务TaskEntity对象
@SuppressLint("ServiceCast")
@ExperimentalMaterial3Api
fun cancelNotificationAlarm(context: Context, task: TaskEntity) {
    val taskId = task.id
    val taskTitle = task.title
    val taskDeadline =
        if (task.deadline != null) Instant.ofEpochMilli(task.deadline).atZone(ZoneId.systemDefault()).toLocalTime()
            .format(
                DateTimeFormatter.ofPattern("HH:mm")
            ) else null
    val alarmManager = context.getSystemService(
        Context.ALARM_SERVICE
    ) as AlarmManager

    val intent = Intent(context, AlarmReceiver::class.java).apply {
        putExtra("task_id", taskId)
        putExtra("task_title", taskTitle)
        putExtra("task_deadline", taskDeadline)
    }

    val pendingIntent = PendingIntent.getBroadcast(
        context,
        taskId,
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
    )

    pendingIntent?.let {
        alarmManager.cancel(it)
        it.cancel()
    }
}
