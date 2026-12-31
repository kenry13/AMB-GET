package com.ambget.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ambget.app.data.local.entity.FavoriteEntity
import com.ambget.app.data.local.entity.ProductEntity
import com.ambget.app.data.local.model.ProductWithPrimaryImage
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY createdAt DESC")
    fun getFavoritesByUserId(userId: Long): Flow<List<FavoriteEntity>>

    @Query("""
        SELECT p.* FROM products p
        INNER JOIN favorites f ON p.id = f.productId
        WHERE f.userId = :userId
        ORDER BY f.createdAt DESC
    """)
    fun getFavoriteProductsByUserId(userId: Long): Flow<List<ProductEntity>>

    @Query("""
        SELECT p.*, (
            SELECT pi.assetName FROM product_images pi 
            WHERE pi.productId = p.id 
            ORDER BY pi.sortOrder ASC 
            LIMIT 1
        ) AS assetName
        FROM products p
        INNER JOIN favorites f ON p.id = f.productId
        WHERE f.userId = :userId
        ORDER BY f.createdAt DESC
    """)
    fun getFavoriteProductsWithImageByUserId(userId: Long): Flow<List<ProductWithPrimaryImage>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND productId = :productId)")
    fun isFavorite(userId: Long, productId: Long): Flow<Boolean>

    @Query("SELECT * FROM favorites WHERE userId = :userId AND productId = :productId LIMIT 1")
    suspend fun findFavorite(userId: Long, productId: Long): FavoriteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND productId = :productId")
    suspend fun deleteFavorite(userId: Long, productId: Long)

    @Delete
    suspend fun deleteFavoriteEntity(favorite: FavoriteEntity)
}
