package io.github.codedrink5154.todoapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.codedrink5154.todoapp.data.PreferencesManager
import io.github.codedrink5154.todoapp.data.local.entity.UserEntity
import io.github.codedrink5154.todoapp.data.repository.UserRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel(
    private val prefsManager: PreferencesManager,
    private val repository: UserRepository,
) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)

    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    /* 用于恢复之前的会话（即自动登录） */
    // 注意⚠️： 该函数会在AppViewModel初始化时执行，也就是在MainActivity初始化时！
    fun restoreSession() {
        val saveId: Int = prefsManager.loadSavedUserId()
        if (_currentUser.value != null || saveId == -1) return
        viewModelScope.launch {
            _currentUser.value = repository.getUserById(saveId)
            if (_currentUser.value == null) prefsManager.clearSavedUser()
            Log.d("AppViewModel", "正以此id自动登录: ${_currentUser.value?.id}")
        }
    }

    /* 保存当前用户的登录状态 */
    fun storeSession() {
        prefsManager.saveUserId(_currentUser.value?.id)
        Log.d("AppViewModel", "保存的用户id: ${_currentUser.value?.id}")
    }

    /* 自动刷新当前用户,并写入登录凭据 */
    fun refreshCurrentUser(username: String) {
        viewModelScope.launch {
            _currentUser.value = repository.getUserByName(username)
            storeSession()
        }
    }

    /* 更新当前用户的用户名 */
    // TODO: 需要数据库相关操作
    fun updateName(newName: String) {
        _currentUser.update { user ->
            user?.copy(username = newName)
        }
    }

    /* 退出登录,并且清空登录凭据 */
    fun logout() {
        _currentUser.value = null
        prefsManager.clearSavedUser()
    }

    init {
        restoreSession()
    }
}
