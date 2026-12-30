package com.ambget.app.data.repository

import com.ambget.app.data.local.dao.OrderDao
import com.ambget.app.data.local.entity.OrderEntity
import com.ambget.app.data.local.entity.OrderItemEntity
import com.ambget.app.data.local.enums.OrderStatus
import com.ambget.app.data.local.model.OrderWithItems
import kotlinx.coroutines.flow.Flow

class OrderRepository(private val orderDao: OrderDao) {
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
}
