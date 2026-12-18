package io.github.codedrink5154.todoapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.codedrink5154.todoapp.data.local.DatabaseProvider
import io.github.codedrink5154.todoapp.data.repository.TaskRepository
import io.github.codedrink5154.todoapp.utils.restoreReminder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync() // 声明存在异步需求，延长生命周期
        val scope = CoroutineScope(Dispatchers.IO)

        scope.launch {
            try {
                val repo = TaskRepository(
                    DatabaseProvider.getDatabase(context.applicationContext).taskDao()
                )
                restoreReminder(context.applicationContext, repo)
            } finally {
                pendingResult.finish() // 创建通知后结束pendingResult，可以结束生命周期
            }
        }
    }
}
