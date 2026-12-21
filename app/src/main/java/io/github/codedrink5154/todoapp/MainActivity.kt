package io.github.codedrink5154.todoapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.codedrink5154.todoapp.data.PreferencesManager
import io.github.codedrink5154.todoapp.data.local.DatabaseProvider
import io.github.codedrink5154.todoapp.data.repository.SettingsRepository
import io.github.codedrink5154.todoapp.data.repository.UserRepository
import io.github.codedrink5154.todoapp.notification.NotificationHelper
import io.github.codedrink5154.todoapp.ui.theme.TodoAppTheme
import io.github.codedrink5154.todoapp.ui.screen.MainScreen
import io.github.codedrink5154.todoapp.viewmodel.AppViewModel
import io.github.codedrink5154.todoapp.viewmodel.DarkMode
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels {
        viewModelFactory {
            initializer {
                val database = DatabaseProvider.getDatabase(applicationContext)
                val userRepository = UserRepository(database.userDao())
                val settingsRepository = SettingsRepository(applicationContext)
                AppViewModel(
                    prefsManager = PreferencesManager(applicationContext),
                    userRepository = userRepository,
                    settingsRepository = settingsRepository,
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        // 创建通知渠道
        NotificationHelper(applicationContext).createChannel()

        enableEdgeToEdge()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                appViewModel.logoutEvent.collect {
                    restartActivity()
                }
            }
        }

        setContent {
            // 从appViewModel中获取动态取色设置
            val enableDynamicColor: Boolean by appViewModel.enableDynamicColor.collectAsStateWithLifecycle()
            // 获取深色模式设置
            val darkMode: DarkMode by appViewModel.darkMode.collectAsStateWithLifecycle()
            // 获取AMOLED设置
            val amoledMode: Boolean by appViewModel.amoledMode.collectAsStateWithLifecycle()

            TodoAppTheme(
                darkTheme = when (darkMode) {
                    DarkMode.FOLLOW_SYSTEM -> isSystemInDarkTheme()
                    DarkMode.DARK -> true
                    DarkMode.LIGHT -> false
                },
                amoledMode = amoledMode,
                dynamicColor = enableDynamicColor
            ) {
                MainScreen(appViewModel = appViewModel)
            }
        }
    }

    fun restartActivity() {
        val intent = Intent(
            this@MainActivity,
            MainActivity::class.java
        ).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
