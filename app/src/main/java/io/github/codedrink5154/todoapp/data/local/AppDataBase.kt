package io.github.codedrink5154.todoapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.db.SupportSQLiteDatabase
import io.github.codedrink5154.todoapp.data.local.dao.TaskDao
import io.github.codedrink5154.todoapp.data.local.dao.UserDao
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import io.github.codedrink5154.todoapp.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, TaskEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            ALTER TABLE tasks
            ADD COLUMN pinned INTEGER NOT NULL DEFAULT 0
            """.trimIndent()
        )
    }
}
