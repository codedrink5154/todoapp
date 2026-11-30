package io.github.codedrink5154.todoapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users", // 设置表名为"users"
    indices = [
        Index(value = ["username"], unique = true) // 不允许用户重名
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val username: String,

    val password: String,
)
