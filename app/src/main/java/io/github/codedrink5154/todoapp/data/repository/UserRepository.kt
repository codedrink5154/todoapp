package io.github.codedrink5154.todoapp.data.repository

import io.github.codedrink5154.todoapp.data.local.dao.UserDao
import io.github.codedrink5154.todoapp.data.local.entity.UserEntity

class UserRepository(
    private val userDao: UserDao
) {

    /* 根据账户名查询用户 */
    suspend fun getUserByName(name: String): UserEntity? {
        return userDao.getUserByName(name)
    }

    /* 根据id查询用户 */
    suspend fun getUserById(id: Int): UserEntity? {
        return userDao.getUserById(id)
    }

    /* 修改昵称, 保持id和账户名称不变 */
    suspend fun updateUsername(userEntity: UserEntity) {
        return userDao.update(userEntity)
    }

    /* 修改密码, 保持id不变 */
    suspend fun updatePassword(userEntity: UserEntity) {
        return userDao.update(userEntity)
    }

    /* 登录 */
    suspend fun login(
        accountName: String,
        password: String
    ): UserEntity? {
        return userDao.login(accountName, password)
    }

    /* 注册 */
    suspend fun register(
        accountName: String,
        password: String
    ): Boolean {

        // 1. 检查是否存在同名用户
        val existingUser = userDao.getUserByName(accountName)

        if (existingUser != null) {
            return false
        }

        // 2. 创建用户
        val user = UserEntity(
            accountName = accountName,
            username = "新用户", // 暂时先用这个默认名称吧。。。
            password = password
        )

        // 3. 插入数据库
        return userDao.insertUser(user) != -1L
    }
}
