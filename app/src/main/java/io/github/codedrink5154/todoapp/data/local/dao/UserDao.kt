package io.github.codedrink5154.todoapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import io.github.codedrink5154.todoapp.data.local.entity.UserEntity

@Dao
interface UserDao {

    @Insert
    suspend fun insert(user: UserEntity)

    @Delete
    suspend fun delete(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteById(userId: Int)

    @Update
    suspend fun update(user: UserEntity)

    @Query("SELECT * FROM users")
    suspend fun getAllTasks(): List<UserEntity> // 只需获取一次，不需要Flow式获取
}
