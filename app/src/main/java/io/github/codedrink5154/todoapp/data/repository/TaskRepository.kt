package io.github.codedrink5154.todoapp.data.repository

import android.util.Log
import io.github.codedrink5154.todoapp.data.local.dao.TaskDao
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao
) {
    /* 一次性获取全部任务 */
    suspend fun getAllTasks(): List<TaskEntity> {
        return taskDao.getAllTasks()
    }

    /* 获取任务，但是只取前10个，用于小组件 */
    suspend fun getTaskByIdLimit10(ownerId: Int): List<TaskEntity> {
        return taskDao.getTasksByIdLimit10(ownerId)
    }

    /* 获取未完成任务数量，用于小组件 */
    suspend fun getTaskCount(ownerId: Int): Int {
        return taskDao.getTaskCount(ownerId)
    }

    /* 通过用户Id获取该用户的任务 */
    fun getTaskByUserId(ownerId: Int): Flow<List<TaskEntity>> {
        Log.d("TaskRepository", "获取了用户 $ownerId 的任务")
        return taskDao.getTasksByUserId(ownerId)
    }

    /* 获取某个用户的置顶任务 */
    fun getPinnedTasksByUserId(ownerId: Int): Flow<List<TaskEntity>> {
        return taskDao.getPinnedTasksByUserId(ownerId)
    }

    /* 创建新任务 */
    /* 保险起见先用可空类型 */
    suspend fun createNewTask(task: TaskEntity?) {
        if (task == null) return
        taskDao.createNewTask(task)
        Log.d("TaskRepository", "为用户创建了任务,用户id: ${task.ownerId}")
    }

    /* 删除任务 */
    suspend fun deleteTask(task: TaskEntity?) {
        if (task == null) return
        taskDao.deleteTask(task)
        Log.d("TaskRepository", "为用户删除了任务,用户id: ${task.ownerId}")
    }

    /* 更新任务 */
    suspend fun updateTask(task: TaskEntity?) {
        if (task == null) return
        taskDao.updateTask(task)
        Log.d("TaskRepository", "为用户更新了任务,用户id: ${task.ownerId}")
    }

}
