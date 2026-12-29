package io.github.codedrink5154.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.github.codedrink5154.todoapp.data.repository.SettingsRepository
import io.github.codedrink5154.todoapp.data.repository.TaskRepository
import io.github.codedrink5154.todoapp.data.repository.UserRepository

/* ViewModel 工厂 */
class ViewModelFactory<T>(
    private val repository: T
) : ViewModelProvider.Factory {

    // 泛型约束
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        return when (modelClass) {
            AuthViewModel::class.java -> AuthViewModel(repository as UserRepository) as T
            SettingsViewModel::class.java -> SettingsViewModel(repository as SettingsRepository) as T

            else -> throw IllegalArgumentException("未知的ViewModel Class")
        }
    }
}

/* 带有设置repo的工厂 */
class SettingVMFactory<T>(
    private val repository: T,
    private val settingRepo: SettingsRepository,
) : ViewModelProvider.Factory {

    // 泛型约束
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        return when (modelClass) {
            FocusViewModel::class.java -> FocusViewModel(repository as TaskRepository, settingRepo) as T
            TodoViewModel::class.java -> TodoViewModel(repository as TaskRepository, settingRepo) as T

            else -> throw IllegalArgumentException("未知的ViewModel Class")
        }
    }
}
