package io.github.codedrink5154.todoapp.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import io.github.codedrink5154.todoapp.data.local.dataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(
    private val context: Context
) {
    /* 动态取色 */
    // 声明键
    val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")

    // 读取所用的Flow
    val dynamicColorFlow: Flow<Boolean> =
        context.dataStore.data.map {
            it[KEY_DYNAMIC_COLOR] ?: true
        }

    // 写入
    suspend fun setDynamicColor(value: Boolean) {
        context.dataStore.edit {
            it[KEY_DYNAMIC_COLOR] = value
        }
    }

}
