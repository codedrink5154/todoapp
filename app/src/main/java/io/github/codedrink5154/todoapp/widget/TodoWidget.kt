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
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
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
import io.github.codedrink5154.todoapp.ui.theme.TodoAppTheme

class TodoWidget : GlanceAppWidget() {
    companion object {
        val todoList = listOf(
            "开发小组件功能",
            "买咖啡☕",
            "吃饭"
        )
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme(
                colors = WidgetTheme.colorScheme
            ) {
                LazyColumn(
                    modifier = GlanceModifier.fillMaxSize().background(GlanceTheme.colors.background)
                        .clickable(
                            actionStartActivity<MainActivity>()
                        )

                ) {
                    item {
                        Text(
                            text = "待办列表:",
                            modifier = GlanceModifier.padding(horizontal = 14.dp, vertical = 6.dp).fillMaxWidth(),
                            style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 18.sp)
                        )
                        Spacer(GlanceModifier.height(2.dp))
                    }
                    items(todoList) { task ->
                        TaskRow(task)
                    }
                }
            }
        }
    }
}

@Composable
fun TaskRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp)
    ) {
        Text(
            text = "○ ",
            style = TextStyle(color = GlanceTheme.colors.secondary)
        )
        Text(
            text = text,
            style = TextStyle(color = GlanceTheme.colors.onBackground)
        )
    }
}
