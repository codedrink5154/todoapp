package io.github.codedrink5154.todoapp.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users", // 设置表名为"users"
    indices = [
        Index(value = ["accountName"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val accountName: String, // 不允许重复，必须为英文

    val username: String, // 可以重复，UTF-8

    val password: String,
)
