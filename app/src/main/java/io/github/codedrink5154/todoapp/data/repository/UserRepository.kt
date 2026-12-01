package io.github.codedrink5154.todoapp.data.repository

import io.github.codedrink5154.todoapp.data.local.dao.UserDao
import io.github.codedrink5154.todoapp.data.local.entity.UserEntity

class UserRepository(
    private val userDao: UserDao
) {

    /* 根据name查询用户 */
    suspend fun getUserByName(name: String): UserEntity? {
        return userDao.getUserByName(name)
    }

    /* 根据id查询用户 */
    suspend fun getUserById(id: Int): UserEntity? {
        return userDao.getUserById(id)
    }

    /* 修改用户名, 保持id不变 */
    suspend fun updateUsername(userEntity: UserEntity) {
        return userDao.update(userEntity)
    }

    /* 修改密码, 保持id不变 */
    suspend fun updatePassword(userEntity: UserEntity) {
        return userDao.update(userEntity)
    }

    /* 登录 */
    suspend fun login(
        username: String,
        password: String
    ): UserEntity? {
        return userDao.login(username, password)
    }

    /* 注册 */
    suspend fun register(
        username: String,
        password: String
    ): Boolean {

        // 1. 检查用户名是否存在
        val existingUser = userDao.getUserByName(username)

        if (existingUser != null) {
            return false
        }

        // 2. 创建用户
        val user = UserEntity(
            username = username,
            password = password
        )

        // 3. 插入数据库
        return userDao.insertUser(user) != -1L
    }
}
