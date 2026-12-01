package io.github.codedrink5154.todoapp.data

import android.content.Context

class PreferencesManager(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("lastUser", Context.MODE_PRIVATE)

    /* 读取保存的用户Id */
    fun loadSavedUserId(): Int {
        return prefs.getInt("lastUser", -1)
    }

    /* 将用户Id保存到本地文件中 */
    fun saveUserId(id: Int?) {
        if (id == null) return
        prefs.edit().putInt("lastUser", id).apply()
    }

    /* 移除登录凭据 */
    fun clearSavedUser() {
        prefs.edit().remove("lastUser").apply()
    }
}
