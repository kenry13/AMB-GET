package com.ambget.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ambget.app.ui.feature.auth.LoginScreen
import com.ambget.app.ui.feature.auth.RegisterScreen
import com.ambget.app.ui.feature.auth.SplashScreen
import com.ambget.app.ui.feature.cart.CartScreen
import com.ambget.app.ui.feature.catalog.CatalogScreen
import com.ambget.app.ui.feature.category.CategoryScreen
import com.ambget.app.ui.feature.checkout.CheckoutScreen
import com.ambget.app.ui.feature.confirmation.OrderConfirmationScreen
import com.ambget.app.ui.feature.detail.ProductDetailScreen
import com.ambget.app.ui.feature.home.HomeScreen
import com.ambget.app.ui.feature.profile.ProfileScreen
import com.ambget.app.ui.feature.order.OrderHistoryScreen
import com.ambget.app.ui.feature.search.SearchScreen
import com.ambget.app.ui.feature.wishlist.WishlistScreen
import com.ambget.app.ui.feature.order.OrderDetailScreen

@Composable
fun AmbBottomBar(
    navController: NavController,
    currentRoute: String?,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.screen.route
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                selected = selected,
                onClick = {
                    if (currentRoute != item.screen.route) {
                        navController.navigate(item.screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.secondary,
                    selectedTextColor = MaterialTheme.colorScheme.secondary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                )
            )
        }
    }
}

@Composable
fun AmbNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val navigateToCart: () -> Unit = {
        navController.navigate(Screen.Cart.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)) },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300)) },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)) },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300)) },
        predictivePopEnterTransition = { slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)) },
        predictivePopExitTransition = { slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300)) }
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Login.route) { backStackEntry ->
            val registerSuccessMsg = backStackEntry.savedStateHandle.remove<String>("register_success_msg")
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                registerSuccessMessage = registerSuccessMsg
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = { successMsg ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("register_success_msg", successMsg)
                    navController.popBackStack()
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // Bottom Nav destinations (fade transition)
        composable(
            route = Screen.Home.route,
            enterTransition = { fadeIn(animationSpec = tween(200)) },
            exitTransition = { fadeOut(animationSpec = tween(200)) },
            popEnterTransition = { fadeIn(animationSpec = tween(200)) },
            popExitTransition = { fadeOut(animationSpec = tween(200)) }
        ) {
            HomeScreen(
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onNavigateToCategory = { navController.navigate(Screen.Category.route) },
                onNavigateToCatalog = { catId, q -> navController.navigate(Screen.Catalog.createRoute(catId, q)) },
                onNavigateToDetail = { prodId -> navController.navigate(Screen.ProductDetail.createRoute(prodId)) },
                onNavigateToCart = navigateToCart
            )
        }
        composable(
            route = Screen.Category.route,
            enterTransition = { fadeIn(animationSpec = tween(200)) },
            exitTransition = { fadeOut(animationSpec = tween(200)) },
            popEnterTransition = { fadeIn(animationSpec = tween(200)) },
            popExitTransition = { fadeOut(animationSpec = tween(200)) }
        ) {
            CategoryScreen(
                onSelectCategory = { catId -> navController.navigate(Screen.Catalog.createRoute(categoryId = catId)) }
            )
        }
        composable(
            route = Screen.Wishlist.route,
            enterTransition = { fadeIn(animationSpec = tween(200)) },
            exitTransition = { fadeOut(animationSpec = tween(200)) },
            popEnterTransition = { fadeIn(animationSpec = tween(200)) },
            popExitTransition = { fadeOut(animationSpec = tween(200)) }
        ) {
            WishlistScreen(
                onNavigateToDetail = { prodId -> navController.navigate(Screen.ProductDetail.createRoute(prodId)) },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                }
            )
        }
        composable(
            route = Screen.Cart.route,
            enterTransition = { fadeIn(animationSpec = tween(200)) },
            exitTransition = { fadeOut(animationSpec = tween(200)) },
            popEnterTransition = { fadeIn(animationSpec = tween(200)) },
            popExitTransition = { fadeOut(animationSpec = tween(200)) }
        ) {
            CartScreen(
                onNavigateToCheckout = { navController.navigate(Screen.Checkout.route) },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                }
            )
        }
        composable(
            route = Screen.Profile.route,
            enterTransition = { fadeIn(animationSpec = tween(200)) },
            exitTransition = { fadeOut(animationSpec = tween(200)) },
            popEnterTransition = { fadeIn(animationSpec = tween(200)) },
            popExitTransition = { fadeOut(animationSpec = tween(200)) }
        ) {
            ProfileScreen(
                onNavigateToOrderHistory = { navController.navigate(Screen.OrderHistory.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Other screens
        composable(Screen.Search.route) {
            SearchScreen(
                onSearch = { query -> navController.navigate(Screen.Catalog.createRoute(query = query)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.Catalog.route,
            arguments = listOf(
                navArgument("categoryId") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("query") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId")
            val query = backStackEntry.arguments?.getString("query")
            CatalogScreen(
                categoryId = categoryId,
                query = query,
                onBack = { navController.popBackStack() },
                onNavigateToDetail = { prodId -> navController.navigate(Screen.ProductDetail.createRoute(prodId)) }
            )
        }
        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: "1"
            ProductDetailScreen(
                productId = productId,
                onNavigateToCart = navigateToCart,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Checkout.route) {
            CheckoutScreen(
                onConfirmCheckout = { orderId ->
                    navController.navigate(Screen.OrderConfirmation.createRoute(orderId)) {
                        popUpTo(Screen.Checkout.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.OrderConfirmation.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId")
            OrderConfirmationScreen(
                orderId = orderId,
                onViewOrders = {
                    navController.navigate(Screen.OrderHistory.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                },
                onBackToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                }
            )
        }
        composable(Screen.OrderHistory.route) {
            OrderHistoryScreen(
                onNavigateToDetail = { orderId -> navController.navigate(Screen.OrderDetail.createRoute(orderId)) },
                onBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                }
            )
        }
        composable(
            route = Screen.OrderDetail.route,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: "1"
            OrderDetailScreen(
                orderId = orderId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
