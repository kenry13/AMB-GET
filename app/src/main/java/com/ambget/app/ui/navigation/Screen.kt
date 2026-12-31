package com.ambget.app.ui.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    
    // Bottom nav destinations
    object Home : Screen("home")
    object Category : Screen("category")
    object Wishlist : Screen("wishlist")
    object Cart : Screen("cart")
    object Profile : Screen("profile")

    // Other screens with arguments
    object Search : Screen("search")
    object Catalog : Screen("catalog?categoryId={categoryId}&query={query}") {
        fun createRoute(categoryId: String? = null, query: String? = null): String {
            val catParam = if (categoryId != null) "categoryId=$categoryId" else ""
            val queryParam = if (query != null) "query=${Uri.encode(query)}" else ""
            val params = listOf(catParam, queryParam).filter { it.isNotEmpty() }.joinToString("&")
            return if (params.isNotEmpty()) "catalog?$params" else "catalog"
        }
    }
    object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(productId: String): String = "product_detail/$productId"
    }
    object Checkout : Screen("checkout")
    object OrderConfirmation : Screen("order_confirmation/{orderId}") {
        fun createRoute(orderId: Long): String = "order_confirmation/$orderId"
        fun createRoute(orderId: String): String = "order_confirmation/$orderId"
    }
    object OrderHistory : Screen("order_history")
    object OrderDetail : Screen("order_detail/{orderId}") {
        fun createRoute(orderId: String): String = "order_detail/$orderId"
        fun createRoute(orderId: Long): String = "order_detail/$orderId"
    }
}

data class BottomNavItem(
    val title: String,
    val screen: Screen,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem("Beranda", Screen.Home, Icons.Filled.Home),
    BottomNavItem("Kategori", Screen.Category, Icons.Filled.Menu),
    BottomNavItem("Favorit", Screen.Wishlist, Icons.Filled.Favorite),
    BottomNavItem("Keranjang", Screen.Cart, Icons.Filled.ShoppingCart),
    BottomNavItem("Profil", Screen.Profile, Icons.Filled.Person)
)
