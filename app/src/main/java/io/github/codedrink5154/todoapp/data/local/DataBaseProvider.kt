package io.github.codedrink5154.todoapp.data.local

import android.content.Context
import androidx.room.Room

/* 用于提供全局单例对象 */
object DatabaseProvider {

    @Volatile // 确保多线程可见性
    private var INSTANCE: AppDatabase? = null
    // INSTANCE用于保存数据库实例

    fun getDatabase(context: Context): AppDatabase {

        // 同步锁，防止多个线程重复创建数据库对象
        // 使用了“双重检查锁 Double-Checked Locking”
        return INSTANCE ?: synchronized(this) {

            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "app_database"
            ).addMigrations(MIGRATION_1_2)
                .build().also {
                    INSTANCE = it // 保存到INSTANCE
                }
        }
    }
}
