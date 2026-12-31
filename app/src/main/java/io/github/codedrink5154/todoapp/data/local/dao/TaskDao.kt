package io.github.codedrink5154.todoapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    /* 查询所有任务，用于恢复任务提醒 */
    @Query("SELECT * FROM tasks")
    suspend fun getAllTasks(): List<TaskEntity>

    /* 查询任务，但是只取前10条 */
    @Query(
        """
        SELECT * FROM tasks
        WHERE ownerId = :ownerId AND done = 0
        ORDER BY
            CASE WHEN deadline IS NULL THEN 1 ELSE 0 END ASC,
            deadline ASC
        LIMIT 10
        """
    )
    suspend fun getTasksByIdLimit10(ownerId: Int): List<TaskEntity>

    /* 获取未完成任务数量 */
    @Query(
        """
        SELECT COUNT(*) FROM tasks
        WHERE ownerId = :ownerId AND done = 0
        """
    )
    suspend fun getTaskCount(ownerId: Int): Int

    /* 查询某个用户的任务, 返回Flow */
    // 默认按创建时间排序，越新越前
    @Query(
        """
        SELECT * FROM tasks
        WHERE ownerId = :ownerId
        ORDER BY
            done ASC,
            pinned DESC,
            createdAt DESC
    """
    )
    fun getTasksByUserId(ownerId: Int): Flow<List<TaskEntity>>

    /* 查询某个用户的置顶任务 */
    @Query(
        """
        SELECT * FROM tasks
        WHERE ownerId = :ownerId AND pinned = 1
        ORDER BY
            deadline ASC
        """
    )
    fun getPinnedTasksByUserId(ownerId: Int): Flow<List<TaskEntity>>

    /* 创建新的任务 */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun createNewTask(task: TaskEntity)

    /* 更新任务 */
    @Update
    suspend fun updateTask(task: TaskEntity)

    /* 删除任务 */
    @Delete
    suspend fun deleteTask(task: TaskEntity)

}
