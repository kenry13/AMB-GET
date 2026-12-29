package com.ambget.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ambget.app.data.local.dao.CartDao
import com.ambget.app.data.local.dao.FavoriteDao
import com.ambget.app.data.local.dao.OrderDao
import com.ambget.app.data.local.dao.ProductDao
import com.ambget.app.data.local.dao.SearchHistoryDao
import com.ambget.app.data.local.dao.UserDao
import com.ambget.app.data.local.entity.CartItemEntity
import com.ambget.app.data.local.entity.CategoryEntity
import com.ambget.app.data.local.entity.CompatibilityEntity
import com.ambget.app.data.local.entity.FavoriteEntity
import com.ambget.app.data.local.entity.OrderEntity
import com.ambget.app.data.local.entity.OrderItemEntity
import com.ambget.app.data.local.entity.ProductCompatibilityEntity
import com.ambget.app.data.local.entity.ProductEntity
import com.ambget.app.data.local.entity.ProductImageEntity
import com.ambget.app.data.local.entity.ProductSpecEntity
import com.ambget.app.data.local.entity.SearchHistoryEntity
import com.ambget.app.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        ProductImageEntity::class,
        ProductSpecEntity::class,
        CompatibilityEntity::class,
        ProductCompatibilityEntity::class,
        FavoriteEntity::class,
        CartItemEntity::class,
        SearchHistoryEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AmbGetDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun cartDao(): CartDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun orderDao(): OrderDao
}
