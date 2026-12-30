package com.ambget.app.data.repository

import com.ambget.app.data.local.dao.CartDao
import com.ambget.app.data.local.entity.CartItemEntity
import com.ambget.app.data.local.model.CartItemWithProduct
import kotlinx.coroutines.flow.Flow

class CartRepository(private val cartDao: CartDao) {
    fun getCartItemsByUserId(userId: Long): Flow<List<CartItemEntity>> =
        cartDao.getCartItemsByUserId(userId)

    fun getCartItemsWithProductsByUserId(userId: Long): Flow<List<CartItemWithProduct>> =
        cartDao.getCartItemsWithProductsByUserId(userId)

    suspend fun findCartItemsWithProductsByUserId(userId: Long): List<CartItemWithProduct> =
        cartDao.findCartItemsWithProductsByUserId(userId)

    fun getCartItem(userId: Long, productId: Long): Flow<CartItemEntity?> =
        cartDao.getCartItem(userId, productId)

    fun getCartCount(userId: Long): Flow<Int> =
        cartDao.getCartCount(userId)

    suspend fun addToCart(userId: Long, productId: Long, quantity: Int = 1) {
        val existingItem = cartDao.findCartItem(userId, productId)
        if (existingItem != null) {
            cartDao.updateQuantity(userId, productId, existingItem.quantity + quantity)
        } else {
            cartDao.insertCartItem(CartItemEntity(userId = userId, productId = productId, quantity = quantity))
        }
    }

    suspend fun updateQuantity(userId: Long, productId: Long, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteCartItem(userId, productId)
        } else {
            cartDao.updateQuantity(userId, productId, quantity)
        }
    }

    suspend fun removeFromCart(userId: Long, productId: Long) {
        cartDao.deleteCartItem(userId, productId)
    }

    suspend fun clearCart(userId: Long) {
        cartDao.clearCartByUserId(userId)
    }
}
