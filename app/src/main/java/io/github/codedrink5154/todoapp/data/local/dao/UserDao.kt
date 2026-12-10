package io.github.codedrink5154.todoapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import io.github.codedrink5154.todoapp.data.local.entity.UserEntity

@Dao
interface UserDao {
    /* 根据名称查找用户 */
    @Query("SELECT * FROM users WHERE accountName = :accountName ")
    suspend fun getUserByName(accountName: String): UserEntity?

    /* 根据Id查询用户 */
    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): UserEntity?

    /* 登录验证 */
    @Query(
        """
        SELECT * FROM users
        WHERE accountName = :accountName
        AND password = :password
        LIMIT 1
        """
    )
    suspend fun login(
        accountName: String,
        password: String,
    ): UserEntity?

    /* 插入新用户 */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: UserEntity): Long

    @Delete
    suspend fun delete(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteById(userId: Int)

    /* 更新用户信息 */
    @Update
    suspend fun update(user: UserEntity)

    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<UserEntity> // 只需获取一次，不需要Flow式获取
}
