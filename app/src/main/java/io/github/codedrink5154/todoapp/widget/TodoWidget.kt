package io.github.codedrink5154.todoapp.widget

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import io.github.codedrink5154.todoapp.MainActivity
import io.github.codedrink5154.todoapp.data.PreferencesManager
import io.github.codedrink5154.todoapp.data.local.DatabaseProvider
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import io.github.codedrink5154.todoapp.data.repository.TaskRepository

class TodoWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        Log.d("TodoWidget", "执行provideGlance")
        var taskCount = 0
        val database = DatabaseProvider.getDatabase(context)
        val taskDao = database.taskDao()
        val prefs = PreferencesManager(context)
        val userId = prefs.loadSavedUserId()
        val taskRepo = TaskRepository(taskDao)
        taskCount = taskRepo.getTaskCount(userId)

        provideContent {
            Log.d("TodoWidget", "开始加载UI")
            Log.d("TodoWidget", "开始更新任务")
            val todoList = taskRepo.getTaskByIdLimit10(userId).collectAsState(emptyList<TaskEntity>())
            Log.d("TodoWidget", "任务更新完成")
            GlanceTheme(
                colors = WidgetTheme.colorScheme
            ) {
                Column(
                    modifier = GlanceModifier.fillMaxSize().background(GlanceTheme.colors.background)
                        .clickable(
                            actionStartActivity<MainActivity>()
                        )
                ) {
                    Row(
                        modifier = GlanceModifier.padding(horizontal = 14.dp, vertical = 6.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AutoGTD",
                            style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 20.sp)
                        )
                        Spacer(GlanceModifier.defaultWeight())
                        if (taskCount != 0)
                            Text(
                                text = "$taskCount 项任务",
                                style = TextStyle(color = GlanceTheme.colors.secondary, fontSize = 12.sp)
                            )
                    }
                    Spacer(GlanceModifier.height(2.dp))
                    if (taskCount != 0)
                        LazyColumn {
                            items(todoList.value) { task ->
                                TaskRow(task.title)
                            }
                        }
                    else
                        Text(
                            text = "没有任务~",
                            style = TextStyle(
                                color = GlanceTheme.colors.secondary,
                                fontSize = 14.sp
                            ),
                            modifier = GlanceModifier.padding(horizontal = 18.dp)
                        )
                }
            }
        }
    }
}

/* 更新待办小组件 */
suspend fun updateTodoWidget(context: Context) {
    Log.d("TodoWidget", "正在更新小组件")
    TodoWidget().updateAll(context.applicationContext)
}

@Composable
fun TaskRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp)
    ) {
        Text(
            text = "∙ $text",
            style = TextStyle(color = GlanceTheme.colors.onBackground, fontSize = 15.sp)
        )
    }
}
