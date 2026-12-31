package com.ambget.app.data.repository

import androidx.room.withTransaction
import com.ambget.app.data.local.AmbGetDatabase
import com.ambget.app.data.local.dao.CartDao
import com.ambget.app.data.local.dao.OrderDao
import com.ambget.app.data.local.dao.ProductDao
import com.ambget.app.data.local.entity.OrderEntity
import com.ambget.app.data.local.entity.OrderItemEntity
import com.ambget.app.data.local.enums.OrderStatus
import com.ambget.app.data.local.model.OrderWithItems
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import java.util.Locale

class OrderRepository(
    private val orderDao: OrderDao,
    private val cartDao: CartDao,
    private val productDao: ProductDao,
    private val database: AmbGetDatabase
) {
    fun getOrdersByUserId(userId: Long): Flow<List<OrderEntity>> =
        orderDao.getOrdersByUserId(userId)

    fun getOrdersWithItemsByUserId(userId: Long): Flow<List<OrderWithItems>> =
        orderDao.getOrdersWithItemsByUserId(userId)

    fun getOrderById(orderId: Long, userId: Long): Flow<OrderEntity?> =
        orderDao.getOrderById(orderId, userId)

    fun getOrderWithItemsById(orderId: Long, userId: Long): Flow<OrderWithItems?> =
        orderDao.getOrderWithItemsById(orderId, userId)

    fun getOrderItemsByOrderId(orderId: Long): Flow<List<OrderItemEntity>> =
        orderDao.getOrderItemsByOrderId(orderId)

    suspend fun insertOrder(order: OrderEntity): Long =
        orderDao.insertOrder(order)

    suspend fun insertOrderItems(items: List<OrderItemEntity>) =
        orderDao.insertOrderItems(items)

    suspend fun insertOrderWithItems(order: OrderEntity, items: List<OrderItemEntity>): Long =
        orderDao.insertOrderWithItems(order, items)

    suspend fun updateOrderStatus(orderId: Long, userId: Long, status: OrderStatus) =
        orderDao.updateOrderStatus(orderId, userId, status)

    suspend fun createOrder(
        userId: Long,
        recipientName: String,
        recipientPhone: String,
        address: String,
        paymentMethod: String
    ): Result<Long> {
        return try {
            database.withTransaction {
                val cartItems = cartDao.findCartItemsWithProductsByUserId(userId)
                if (cartItems.isEmpty()) {
                    throw IllegalStateException("Keranjang kosong.")
                }

                for (item in cartItems) {
                    val product = item.product
                    val requestedQty = item.cartItem.quantity
                    if (product.stock < requestedQty) {
                        throw IllegalStateException("Stok produk '${product.name}' tidak mencukupi (sisa: ${product.stock}, diminta: $requestedQty).")
                    }
                }

                val total = cartItems.sumOf { it.product.price * it.cartItem.quantity }

                val calendar = Calendar.getInstance()
                val year = calendar.get(Calendar.YEAR)
                val orderCount = orderDao.countOrdersForYear(year)
                val sequence = orderCount + 1
                val orderNumber = String.format(Locale.US, "AMB-%d-%04d", year, sequence)

                val orderEntity = OrderEntity(
                    userId = userId,
                    orderNumber = orderNumber,
                    recipientName = recipientName,
                    recipientPhone = recipientPhone,
                    address = address,
                    paymentMethod = paymentMethod,
                    status = OrderStatus.DIPROSES,
                    total = total,
                    createdAt = System.currentTimeMillis()
                )
                val orderId = orderDao.insertOrder(orderEntity)

                val orderItems = cartItems.map { item ->
                    OrderItemEntity(
                        orderId = orderId,
                        productId = item.product.id,
                        productName = item.product.name,
                        unitPrice = item.product.price,
                        quantity = item.cartItem.quantity
                    )
                }
                orderDao.insertOrderItems(orderItems)

                for (item in cartItems) {
                    val newStock = item.product.stock - item.cartItem.quantity
                    productDao.updateProductStock(item.product.id, newStock)
                }

                cartDao.clearCartByUserId(userId)

                Result.success(orderId)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
