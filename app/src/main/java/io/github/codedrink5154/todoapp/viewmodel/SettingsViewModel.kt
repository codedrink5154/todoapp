package io.github.codedrink5154.todoapp.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.codedrink5154.todoapp.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DarkMode(val key: String) {
    FOLLOW_SYSTEM("跟随系统"),
    DARK("深色"),
    LIGHT("浅色");

    companion object {
        fun getKey(element: DarkMode): String {
            return element.key
        }
    }
}

class SettingsViewModel(
    private val repo: SettingsRepository
) : ViewModel() {

    // --外观设置--
    //
    /* 动态取色 */
    val enableDynamicColor = repo.dynamicColorFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true,
    )

    fun setDynamicColor(context: Context, value: Boolean) {
        viewModelScope.launch {
            val res = repo.setDynamicColor(value)
            if (!res) Toast.makeText(context, "设置失败！", Toast.LENGTH_SHORT).show()
        }
    }

    /* 深色模式 */
    val darkMode: StateFlow<DarkMode> = repo.darkModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DarkMode.FOLLOW_SYSTEM,
    )

    fun setDarkMode(context: Context, newSelection: DarkMode) {
        viewModelScope.launch {
            val res = repo.setDarkMode(newSelection)
            if (!res) Toast.makeText(context, "设置失败！", Toast.LENGTH_SHORT).show()
        }
    }

    /* AMOLED模式 */
    val amoledMode: StateFlow<Boolean> = repo.amoledModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

    fun setAmoledMode(context: Context, value: Boolean) {
        viewModelScope.launch {
            val res = repo.setAmoledMode(value)
            if (!res) Toast.makeText(context, "设置失败！", Toast.LENGTH_SHORT).show()
        }
    }

    // --专注页设置--
    //
    /* 隐藏目标 */
    val hideGoal = repo.hideGoalFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

    fun setHideGoal(context: Context, value: Boolean) {
        viewModelScope.launch {
            val res = repo.setHideGoal(value)
            if (!res) Toast.makeText(context, "设置失败！", Toast.LENGTH_SHORT).show()
        }
    }

    /* 自动展开任务列表 */
    val expandTasks = repo.expandTasksFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

    fun setExpandTasks(context: Context, value: Boolean) {
        viewModelScope.launch {
            val res = repo.setExpand(value)
            if (!res) Toast.makeText(context, "设置失败！", Toast.LENGTH_SHORT).show()
        }
    }

    // --行为设置--
    //
    /* 自动登录 */
    private var _enableAutoLogin = MutableStateFlow(true)
    val enableAutoLogin: StateFlow<Boolean> = _enableAutoLogin.asStateFlow()

    fun updateAutoLogin() {
        _enableAutoLogin.update { !it }
    }

    /* 显示任务描述 */
    private var _enableTaskDescription = MutableStateFlow(true)
    val enableTaskDescription: StateFlow<Boolean> = _enableTaskDescription.asStateFlow()

    fun updateTaskDescription() {
        _enableTaskDescription.update { !it }
    }

    /* 权限请求弹窗 */
    private var _enablePermissionRequest = MutableStateFlow(true)
    val enablePermissionRequest: StateFlow<Boolean> = _enablePermissionRequest.asStateFlow()

    fun updatePermissionRequest() {
        _enablePermissionRequest.update { !it }
    }

}
