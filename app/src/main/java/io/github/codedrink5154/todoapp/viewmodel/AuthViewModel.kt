package io.github.codedrink5154.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.codedrink5154.todoapp.data.local.entity.UserEntity
import io.github.codedrink5154.todoapp.data.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: UserRepository) : ViewModel() {
    /* 是否正在注册 */
    private val _isRegister = MutableStateFlow(false)
    val isRegister: StateFlow<Boolean> = _isRegister.asStateFlow()

    /* 输入框内容 */
    private val _name = MutableStateFlow("")
    private val _password = MutableStateFlow("")
    private val _repeatPassword = MutableStateFlow("")

    val name: StateFlow<String> = _name.asStateFlow()
    val password: StateFlow<String> = _password.asStateFlow()
    val repeatPassword: StateFlow<String> = _repeatPassword.asStateFlow()

    /* 登录注册相关 */
    private val _isLoading = MutableStateFlow(false)
    private val _loginSuccess = MutableStateFlow<Boolean?>(null)
    private val _loggedInUser = MutableStateFlow<UserEntity?>(null)
    private val _registerSuccess = MutableStateFlow<Boolean?>(null)

    val isLoading = _isLoading.asStateFlow()
    val loginSuccess = _loginSuccess.asStateFlow()
    val loggedInUser = _loggedInUser.asStateFlow()
    val registerSuccess = _registerSuccess.asStateFlow()


    fun updateName(name: String) {
        _name.update { name }
    }

    fun updatePassword(passwd: String) {
        _password.update { passwd }
    }

    fun updateRepeatPassword(passwd: String) {
        _repeatPassword.update { passwd }
    }

    fun switchRegisterState() {
        _isRegister.update { !it }
    }

    /* 登录,注册后清除成功的状态，避免自动登录 */
    fun clearSuccessState() {
        _loginSuccess.value = null
        _loggedInUser.value = null
        _registerSuccess.value = null
    }

    // 注册新的用户
    fun registerNewAccount(accountName: String, password: String) {
        if (_isLoading.value) return
        viewModelScope.launch {
            _isLoading.value = true
            _registerSuccess.value = null
            try {
                val success = repository.register(accountName.trim(), password)
                _registerSuccess.value = success
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _registerSuccess.value = false
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 登录
    fun tryLogin(accountName: String, password: String) {
        if (_isLoading.value) return
        viewModelScope.launch {
            _isLoading.value = true
            _loginSuccess.value = null
            _loggedInUser.value = null
            try {
                val user = repository.login(accountName.trim(), password)
                // 登录成功-> UserEntity
                // 登录失败-> null
                _loggedInUser.value = user
                _loginSuccess.value = user != null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _loggedInUser.value = null
                _loginSuccess.value = false
            } finally {
                _isLoading.value = false
            }
        }
    }
}
