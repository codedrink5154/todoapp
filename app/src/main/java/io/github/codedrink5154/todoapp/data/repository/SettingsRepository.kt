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

    /* 动态取色 */
    // 声明键
    val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")

    // 读取所用的Flow
    val dynamicColorFlow: Flow<Boolean> =
        safeData.map {
            it[KEY_DYNAMIC_COLOR] ?: true
        }

    // 写入
    suspend fun setDynamicColor(value: Boolean) =
        safeEdit {
            it[KEY_DYNAMIC_COLOR] = value
        }

    /* 深色模式 */
    // 声明键
    val KEY_DARK_MODE = stringPreferencesKey("dark_mode")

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

    // 写入
    // 先转换成字符串再写入，毕竟DataStore原生不支持存枚举~😡
    suspend fun setDarkMode(value: DarkMode): Boolean =
        safeEdit {
            it[KEY_DARK_MODE] = value.key
        }

    /* AMOLED模式 */
    val KEY_AMOLED_MODE = booleanPreferencesKey("amoled_mode")

    // 读取
    val amoledModeFlow: Flow<Boolean> =
        safeData.map {
            it[KEY_AMOLED_MODE] ?: false
        }

    // 写入
    suspend fun setAmoledMode(value: Boolean): Boolean =
        safeEdit {
            it[KEY_AMOLED_MODE] = value
        }

    /* “专注”页面隐藏目标 */
    val KEY_HIDE_GOAL_IN_FOCUS = booleanPreferencesKey("hide_goal_in_focus")

    // 读取
    val hideGoalFlow: Flow<Boolean> =
        safeData.map {
            it[KEY_HIDE_GOAL_IN_FOCUS] ?: false
        }

    // 写入
    suspend fun setHideGoal(value: Boolean): Boolean =
        safeEdit {
            it[KEY_HIDE_GOAL_IN_FOCUS] = value
        }

    /* “专注”页面自动展开任务 */
    val KEY_EXPAND_TASKS_IN_FOCUS = booleanPreferencesKey("expand_tasks_in_focus")

    // 读取
    val expandTasksFlow: Flow<Boolean> =
        safeData.map {
            it[KEY_EXPAND_TASKS_IN_FOCUS] ?: false
        }

    // 写入
    suspend fun setExpand(value: Boolean): Boolean =
        safeEdit {
            it[KEY_EXPAND_TASKS_IN_FOCUS] = value
        }

}
