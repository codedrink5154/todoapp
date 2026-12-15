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
            TodoViewModel::class.java -> TodoViewModel(repository as TaskRepository) as T
            SettingsViewModel::class.java -> SettingsViewModel(repository as SettingsRepository) as T
            FocusViewModel::class.java -> FocusViewModel(repository as TaskRepository) as T

            else -> throw IllegalArgumentException("未知的ViewModel Class")
        }
    }
}
