package com.ambget.app.data.repository

import com.ambget.app.data.local.dao.UserDao
import com.ambget.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    fun getUserById(userId: Long): Flow<UserEntity?> = userDao.getUserById(userId)

    fun getUserByEmail(email: String): Flow<UserEntity?> = userDao.getUserByEmail(email)

    suspend fun findUserByEmail(email: String): UserEntity? = userDao.findUserByEmail(email)

    suspend fun findUserById(userId: Long): UserEntity? = userDao.findUserById(userId)

    suspend fun insertUser(user: UserEntity): Long = userDao.insertUser(user)

    suspend fun updateUser(user: UserEntity) = userDao.updateUser(user)

    suspend fun deleteUser(user: UserEntity) = userDao.deleteUser(user)
}
