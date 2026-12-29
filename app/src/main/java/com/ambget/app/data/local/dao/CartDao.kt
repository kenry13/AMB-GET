package com.ambget.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.ambget.app.data.local.entity.CartItemEntity
import com.ambget.app.data.local.model.CartItemWithProduct
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    fun getCartItemsByUserId(userId: Long): Flow<List<CartItemEntity>>

    @Transaction
    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    fun getCartItemsWithProductsByUserId(userId: Long): Flow<List<CartItemWithProduct>>

    @Transaction
    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    suspend fun findCartItemsWithProductsByUserId(userId: Long): List<CartItemWithProduct>

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND productId = :productId")
    fun getCartItem(userId: Long, productId: Long): Flow<CartItemEntity?>

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND productId = :productId LIMIT 1")
    suspend fun findCartItem(userId: Long, productId: Long): CartItemEntity?

    @Query("SELECT COALESCE(SUM(quantity), 0) FROM cart_items WHERE userId = :userId")
    fun getCartCount(userId: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(cartItem: CartItemEntity)

    @Update
    suspend fun updateCartItem(cartItem: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE userId = :userId AND productId = :productId")
    suspend fun updateQuantity(userId: Long, productId: Long, quantity: Int)

    @Query("DELETE FROM cart_items WHERE userId = :userId AND productId = :productId")
    suspend fun deleteCartItem(userId: Long, productId: Long)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    suspend fun clearCartByUserId(userId: Long)
}
