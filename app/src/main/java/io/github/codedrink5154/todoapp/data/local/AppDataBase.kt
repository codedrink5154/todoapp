package io.github.codedrink5154.todoapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import io.github.codedrink5154.todoapp.data.local.dao.TaskDao
import io.github.codedrink5154.todoapp.data.local.dao.UserDao
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import io.github.codedrink5154.todoapp.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, TaskEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun taskDao(): TaskDao
}
