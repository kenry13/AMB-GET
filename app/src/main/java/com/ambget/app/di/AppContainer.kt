package com.ambget.app.di

import android.content.Context
import androidx.room.Room
import com.ambget.app.data.local.AmbGetDatabase
import com.ambget.app.data.repository.CartRepository
import com.ambget.app.data.repository.FavoriteRepository
import com.ambget.app.data.repository.OrderRepository
import com.ambget.app.data.repository.ProductRepository
import com.ambget.app.data.repository.SearchRepository
import com.ambget.app.data.repository.UserRepository

import com.ambget.app.data.session.SessionManager

interface AppContainer {
    val database: AmbGetDatabase
    val sessionManager: SessionManager
    val userRepository: UserRepository
    val productRepository: ProductRepository
    val favoriteRepository: FavoriteRepository
    val cartRepository: CartRepository
    val searchRepository: SearchRepository
    val orderRepository: OrderRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val database: AmbGetDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AmbGetDatabase::class.java,
            "ambget.db",
        ).build()
    }

    override val sessionManager: SessionManager by lazy {
        SessionManager(context.applicationContext)
    }

    override val userRepository: UserRepository by lazy {
        UserRepository(database.userDao())
    }

    override val productRepository: ProductRepository by lazy {
        ProductRepository(database.productDao())
    }

    override val favoriteRepository: FavoriteRepository by lazy {
        FavoriteRepository(database.favoriteDao())
    }

    override val cartRepository: CartRepository by lazy {
        CartRepository(database.cartDao())
    }

    override val searchRepository: SearchRepository by lazy {
        SearchRepository(database.searchHistoryDao())
    }

    override val orderRepository: OrderRepository by lazy {
        OrderRepository(
            orderDao = database.orderDao(),
            cartDao = database.cartDao(),
            productDao = database.productDao(),
            database = database
        )
    }
}
