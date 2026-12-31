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
        addToCart(userId, productId, quantity, Int.MAX_VALUE)
    }

    suspend fun addToCart(userId: Long, productId: Long, quantity: Int, stock: Int): Pair<Boolean, String> {
        val existingItem = cartDao.findCartItem(userId, productId)
        val currentQty = existingItem?.quantity ?: 0
        val targetQty = currentQty + quantity
        val finalQty = minOf(targetQty, stock)
        val isCapped = targetQty > stock

        if (existingItem != null) {
            cartDao.updateQuantity(userId, productId, finalQty)
        } else {
            cartDao.insertCartItem(CartItemEntity(userId = userId, productId = productId, quantity = finalQty))
        }

        val message = if (isCapped) {
            "Jumlah dibatasi hingga stok maksimum ($stock)."
        } else {
            "Produk berhasil ditambahkan ke keranjang."
        }
        return Pair(isCapped, message)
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
