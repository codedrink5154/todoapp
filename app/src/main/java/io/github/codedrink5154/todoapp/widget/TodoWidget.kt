package io.github.codedrink5154.todoapp.widget

import android.R
import android.content.Context
import android.widget.Toast
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import io.github.codedrink5154.todoapp.MainActivity
import io.github.codedrink5154.todoapp.data.PreferencesManager
import io.github.codedrink5154.todoapp.data.local.DatabaseProvider
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import io.github.codedrink5154.todoapp.data.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TodoWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        var todoList: List<TaskEntity> = emptyList()
        var taskCount = 0
        withContext(Dispatchers.IO) {
            val database = DatabaseProvider.getDatabase(context)
            val taskDao = database.taskDao()
            val prefs = PreferencesManager(context)
            val userId = prefs.loadSavedUserId()
            val taskRepo = TaskRepository(taskDao)
            todoList = taskRepo.getTaskByIdLimit10(userId)
            taskCount = taskRepo.getTaskCount(userId)
        }

        provideContent {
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
                            items(todoList) { task ->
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
