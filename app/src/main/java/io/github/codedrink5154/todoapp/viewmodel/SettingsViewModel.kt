package io.github.codedrink5154.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

class SettingsViewModel : ViewModel() {

    // --外观设置--
    //
    /* 动态取色 */
    private var _enableDynamicColor = MutableStateFlow(true)
    val enableDynamicColor: StateFlow<Boolean> = _enableDynamicColor.asStateFlow()

    fun updateDynamicColor() {
        _enableDynamicColor.update { !it }
    }

    /* 深色模式 */
    private var _darkMode = MutableStateFlow<DarkMode>(DarkMode.FOLLOW_SYSTEM)
    val darkMode: StateFlow<DarkMode> = _darkMode.asStateFlow()

    fun updateDarkTheme(newSelection: DarkMode) {
        _darkMode.update { newSelection }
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
