package com.ambget.app.data.repository

import com.ambget.app.data.local.dao.FavoriteDao
import com.ambget.app.data.local.entity.FavoriteEntity
import com.ambget.app.data.local.entity.ProductEntity
import com.ambget.app.data.local.model.ProductWithPrimaryImage
import kotlinx.coroutines.flow.Flow

class FavoriteRepository(private val favoriteDao: FavoriteDao) {
    fun getFavoritesByUserId(userId: Long): Flow<List<FavoriteEntity>> =
        favoriteDao.getFavoritesByUserId(userId)

    fun getFavoriteProductsByUserId(userId: Long): Flow<List<ProductEntity>> =
        favoriteDao.getFavoriteProductsByUserId(userId)

    fun getFavoriteProductsWithImageByUserId(userId: Long): Flow<List<ProductWithPrimaryImage>> =
        favoriteDao.getFavoriteProductsWithImageByUserId(userId)

    fun isFavorite(userId: Long, productId: Long): Flow<Boolean> =
        favoriteDao.isFavorite(userId, productId)

    suspend fun findFavorite(userId: Long, productId: Long): FavoriteEntity? =
        favoriteDao.findFavorite(userId, productId)

    suspend fun addFavorite(userId: Long, productId: Long, createdAt: Long = System.currentTimeMillis()) {
        val favorite = FavoriteEntity(
            userId = userId,
            productId = productId,
            createdAt = createdAt
        )
        favoriteDao.insertFavorite(favorite)
    }

    suspend fun removeFavorite(userId: Long, productId: Long) {
        favoriteDao.deleteFavorite(userId, productId)
    }
}
