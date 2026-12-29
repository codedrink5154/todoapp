package io.github.codedrink5154.todoapp.data.repository

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.codedrink5154.todoapp.data.local.dataStore
import io.github.codedrink5154.todoapp.viewmodel.DarkMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class SettingsRepository(
    private val context: Context
) {
    companion object {
        /* 动态取色 */
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")

        /* 深色模式 */
        val KEY_DARK_MODE = stringPreferencesKey("dark_mode")

        /* AMOLED模式 */
        val KEY_AMOLED_MODE = booleanPreferencesKey("amoled_mode")

        /* “专注”页面隐藏目标 */
        val KEY_HIDE_GOAL_IN_FOCUS = booleanPreferencesKey("hide_goal_in_focus")

        /* “专注”页面自动展开任务 */
        val KEY_EXPAND_TASKS_IN_FOCUS = booleanPreferencesKey("expand_tasks_in_focus")

        /* "待办"页面排序模式 */
        val KEY_SORT_TYPE = stringPreferencesKey("todo_sort_type")
    }

    /* 更安全的数据读取,用于替代dataStore.data */
    private val safeData: Flow<Preferences> = context.dataStore.data.catch { e ->
        if (e is IOException) {
            emit(emptyPreferences())
        } else {
            Log.w("SettingsRepository", "IO错误，读取失败")
            throw e
        }
    }

    /* 更安全的数据写入 */
    private suspend fun safeEdit(unsafeEdit: suspend (MutablePreferences) -> Unit): Boolean {
        return try {
            context.dataStore.edit(unsafeEdit)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.w("SettingsRepository", "IO错误，写入失败")
            false
        } catch (e: Exception) {
            false
        }
    }

    // 读取
    // 先读取字符串，再转换回枚举类型
    val darkModeFlow: Flow<DarkMode> =
        safeData.map {
            val savedValue = it[KEY_DARK_MODE]

            savedValue?.let { value ->
                DarkMode.entries.firstOrNull { it.key == value }
            }
                ?: DarkMode.FOLLOW_SYSTEM
        }

    /** 枚举设置写入 **/
    // 由于枚举无法直接写入，调用方需要将写入的枚举值转换为String
    suspend fun setEnumValue(key: Preferences.Key<String>, value: String): Boolean =
        safeEdit {
            it[key] = value
        }

    /** 普通设置读取 **/
    fun <T> getValue(key: Preferences.Key<T>, default: T): Flow<T> {
        return safeData.map {
            it[key] ?: default
        }
    }

    /** 普通设置写入**/
    suspend fun <T> setValue(key: Preferences.Key<T>, value: T): Boolean =
        safeEdit { it[key] = value }

}
