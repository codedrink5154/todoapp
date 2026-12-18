package io.github.codedrink5154.todoapp.utils

import android.content.Context
import androidx.compose.material3.ExperimentalMaterial3Api
import io.github.codedrink5154.todoapp.data.repository.TaskRepository

/* 用于恢复任务提醒 */
@OptIn(ExperimentalMaterial3Api::class)
suspend fun restoreReminder(context: Context, repo: TaskRepository) {
    val tasks = repo.getAllTasks()
    if (tasks.isEmpty()) return // 没有任务就直接退出
    tasks.forEach { task ->
        if (task.done || task.deadline == null || task.remind == null) return@forEach // 不满足条件提前退出
        syncAlarmWithTask(context, task)
    }
}
