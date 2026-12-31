package com.ambget.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ambget.app.data.local.entity.OrderEntity
import com.ambget.app.data.local.entity.OrderItemEntity
import com.ambget.app.data.local.enums.OrderStatus
import com.ambget.app.data.local.model.OrderWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun getOrdersByUserId(userId: Long): Flow<List<OrderEntity>>

    @Transaction
    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun getOrdersWithItemsByUserId(userId: Long): Flow<List<OrderWithItems>>

    @Query("SELECT * FROM orders WHERE id = :orderId AND userId = :userId")
    fun getOrderById(orderId: Long, userId: Long): Flow<OrderEntity?>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :orderId AND userId = :userId")
    fun getOrderWithItemsById(orderId: Long, userId: Long): Flow<OrderWithItems?>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    fun getOrderItemsByOrderId(orderId: Long): Flow<List<OrderItemEntity>>

    @Query("SELECT COUNT(*) FROM orders WHERE orderNumber LIKE 'AMB-' || :year || '-%'")
    suspend fun countOrdersForYear(year: Int): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Transaction
    suspend fun insertOrderWithItems(order: OrderEntity, items: List<OrderItemEntity>): Long {
        val orderId = insertOrder(order)
        val itemsWithOrderId = items.map { it.copy(orderId = orderId) }
        insertOrderItems(itemsWithOrderId)
        return orderId
    }

    @Query("UPDATE orders SET status = :status WHERE id = :orderId AND userId = :userId")
    suspend fun updateOrderStatus(orderId: Long, userId: Long, status: OrderStatus)
}
