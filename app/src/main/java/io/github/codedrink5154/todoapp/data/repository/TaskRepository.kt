package io.github.codedrink5154.todoapp.data.repository

import io.github.codedrink5154.todoapp.data.local.dao.TaskDao
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao
) {

    /* 通过用户Id获取该用户的任务 */
    fun getTaskByUserId(ownerId: Int?): Flow<List<TaskEntity>> {
        if (ownerId == null) return
        else return taskDao.getTasksByUserId(ownerId)
    }

}
