package io.github.codedrink5154.todoapp.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.codedrink5154.todoapp.data.repository.SettingsRepository
import kotlinx.coroutines.flow.*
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
    /** 写入设置, 传入键和值 **/
    fun <T> setValue(key: Preferences.Key<T>, value: T, context: Context) {
        viewModelScope.launch {
            val res = repo.setValue(key, value)
            if (!res) Toast.makeText(context, "设置失败！", Toast.LENGTH_SHORT).show()
        }
    }

    // --外观设置--
    //
    /* 动态取色 */
    val enableDynamicColor = repo.getValue(SettingsRepository.KEY_DYNAMIC_COLOR, true).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true,
    )

    /* AMOLED模式 */
    val amoledMode: StateFlow<Boolean> = repo.getValue(SettingsRepository.KEY_AMOLED_MODE, false).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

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


    // --专注页设置--
    //
    /* 隐藏目标 */
    val hideGoal = repo.getValue(SettingsRepository.KEY_HIDE_GOAL_IN_FOCUS, false).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

    /* 自动展开任务列表 */
    val expandTasks = repo.getValue(SettingsRepository.KEY_EXPAND_TASKS_IN_FOCUS, false).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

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
