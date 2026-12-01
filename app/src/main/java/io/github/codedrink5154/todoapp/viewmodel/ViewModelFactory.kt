package io.github.codedrink5154.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.github.codedrink5154.todoapp.data.repository.UserRepository

/* ViewModel 工厂 */
class ViewModelFactory(
    private val repository: UserRepository
) : ViewModelProvider.Factory {

    // 泛型约束
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        return when (modelClass) {
            AuthViewModel::class.java -> AuthViewModel(repository) as T

            else -> throw IllegalArgumentException("未知的ViewModel Class")
        }
    }
}
