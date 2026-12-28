package io.github.codedrink5154.todoapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.codedrink5154.todoapp.data.PreferencesManager
import io.github.codedrink5154.todoapp.data.local.entity.UserEntity
import io.github.codedrink5154.todoapp.data.repository.SettingsRepository
import io.github.codedrink5154.todoapp.data.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel(
    private val prefsManager: PreferencesManager,
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    /* 动态配色状态 */
    val enableDynamicColor: StateFlow<Boolean> =
        settingsRepository.getValue(SettingsRepository.KEY_DYNAMIC_COLOR, true).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true,
        )

    /* 深色模式状态 */
    val darkMode: StateFlow<DarkMode> = settingsRepository.darkModeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DarkMode.FOLLOW_SYSTEM,
    )

    /* AMOLED状态 */
    val amoledMode: StateFlow<Boolean> = settingsRepository.getValue(SettingsRepository.KEY_AMOLED_MODE, false).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
    )

    private var _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private var _isRestoringSession = MutableStateFlow(true)
    val isRestoringSession: StateFlow<Boolean> = _isRestoringSession.asStateFlow()

    private val _logoutEvent = Channel<Unit>(Channel.BUFFERED)
    val logoutEvent = _logoutEvent.receiveAsFlow()

    /* 用于恢复之前的会话（即自动登录） */
    // 注意⚠️： 该函数会在AppViewModel初始化时执行，也就是在MainActivity初始化时！
    fun restoreSession() {
        val savedId = prefsManager.loadSavedUserId()

        if (savedId == -1) {
            _isRestoringSession.value = false
            return
        }

        viewModelScope.launch {
            try {
                _currentUser.value = userRepository.getUserById(savedId)
                if (_currentUser.value == null) {
                    prefsManager.clearSavedUser()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _currentUser.value = null
                prefsManager.clearSavedUser()
            } finally {
                _isRestoringSession.value = false
                Log.d("AppViewModel", "恢复了用户${_currentUser.value?.id}")
            }
        }
    }

    /* 保存当前用户的登录状态 */
    fun storeSession() {
        prefsManager.saveUserId(_currentUser.value?.id)
        Log.d("AppViewModel", "保存的用户id: ${_currentUser.value?.id}")
    }

    /* 登录成功后直接写入当前用户,并保存登录凭据 */
    fun setCurrentUser(user: UserEntity) {
        _currentUser.value = user
        storeSession()
    }

    /* 更新当前用户的昵称 */
    fun updateName(
        newName: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val current = _currentUser.value
            val normalizedName = newName.trim()

            if (current == null || normalizedName.isBlank()) {
                onResult(false)
                return@launch
            }

            if (current.username == normalizedName) {
                onResult(true)
                return@launch
            }

            try {
                val updated = current.copy(username = normalizedName)

                userRepository.updateUsername(updated)
                _currentUser.value = updated
                Log.d("AppViewModel", "用户改名成功")

                onResult(true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AppViewModel", "更新用户名时发生错误: ${e.message}")
                onResult(false)
            }
        }
    }

    /* 更新当前用户的密码 */
    fun updatePassword(
        newPassword: String,
        onResult: (Boolean) -> Unit,
    ) {
        val current = _currentUser.value

        if (current == null || newPassword.isBlank()) {
            onResult(false)
            return
        }

        if (current.password == newPassword) {
            onResult(true)
            return
        }

        viewModelScope.launch {
            try {
                val updated = current.copy(password = newPassword)
                userRepository.updatePassword(updated)

                _currentUser.update { user ->
                    if (user?.id == current.id) updated else user
                }
                onResult(true)
            } catch (e: CancellationException) {
                throw e // 抛出异常，交给协程框架处理
            } catch (e: Exception) {
                Log.e("AppViewModel", "更新密码时发生错误: ${e.message}")
                onResult(false)
            }
        }
    }

    /* 退出登录,并且清空登录凭据 */
    fun logout() {
        if (_currentUser.value == null) return
        _currentUser.value = null
        prefsManager.clearSavedUser()
        val result = _logoutEvent.trySend(Unit)
        if (result.isFailure) {
            Log.w("AppViewModel", "退出登录事件发送失败")
        } else Log.d("AppViewModel", "已退出登录，并清理了登录凭据")
    }

    init {
        restoreSession()
    }
}
