package io.github.codedrink5154.todoapp.ui.screen

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.core.net.toUri
import io.github.codedrink5154.todoapp.ui.components.ButtonField

@Composable
fun AppIcon() {

    val context = LocalContext.current
    val appIcon = remember {
        context.packageManager.getApplicationIcon(context.packageName).toBitmap().asImageBitmap()
    }

    Image(
        bitmap = appIcon,
        contentDescription = "本应用的图标"
    )
}

@Composable
fun AboutScreen(innerPadding: PaddingValues) {
    val context = LocalContext.current
    val versionName = "0.1.4"
    Column(
        modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(160.dp))
        AppIcon()
        Spacer(Modifier.height(10.dp))
        Text(
            text = "AutoGTD",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "版本 $versionName",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "一款力求简洁优雅的待办应用",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Spacer(Modifier.height(24.dp))
        ButtonField(Icons.Outlined.Book, "代码仓库", MaterialTheme.colorScheme.secondary) {
            openExternally(
                context, uri = "https://github.com/codedrink5154/todoapp".toUri()
            )
        }
        Spacer(Modifier.height(8.dp))
        ButtonField(Icons.Outlined.BugReport, "问题反馈", MaterialTheme.colorScheme.secondary) {
            openExternally(
                context, uri = "https://github.com/codedrink5154/todoapp/issues".toUri()
            )
        }
        Spacer(Modifier.height(8.dp))
        ButtonField(Icons.Outlined.Person, "开发者主页", MaterialTheme.colorScheme.secondary) {
            openExternally(
                context, uri = "https://github.com/codedrink5154".toUri()
            )
        }
    }
}

/** 系统打开 */
fun openExternally(context: Context, uri: Uri) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, uri)
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        println("没有找到可以打开该链接的应用")
    }
}
