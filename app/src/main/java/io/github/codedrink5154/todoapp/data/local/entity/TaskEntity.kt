package io.github.codedrink5154.todoapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int,

    val ownerId: Int,

    val title: String,
    val category: String?,
    val description: String = "",
    val deadline: Long?,
    val remind: Int?, // 在remind分钟前提醒
    val done: Boolean = false,
    val pinned: Boolean = false,
    val createdAt: Long,
)
