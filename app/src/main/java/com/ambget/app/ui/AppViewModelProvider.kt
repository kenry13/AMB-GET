package com.ambget.app.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ambget.app.AmbGetApplication
import com.ambget.app.ui.feature.auth.LoginViewModel
import com.ambget.app.ui.feature.auth.RegisterViewModel
import com.ambget.app.ui.feature.auth.SplashViewModel
import com.ambget.app.ui.feature.cart.CartViewModel
import com.ambget.app.ui.feature.catalog.CatalogViewModel
import com.ambget.app.ui.feature.category.CategoryViewModel
import com.ambget.app.ui.feature.checkout.CheckoutViewModel
import com.ambget.app.ui.feature.confirmation.OrderConfirmationViewModel
import com.ambget.app.ui.feature.detail.ProductDetailViewModel
import com.ambget.app.ui.feature.home.HomeViewModel
import com.ambget.app.ui.feature.order.OrderDetailViewModel
import com.ambget.app.ui.feature.order.OrderHistoryViewModel
import com.ambget.app.ui.feature.profile.ProfileViewModel
import com.ambget.app.ui.feature.search.SearchViewModel
import com.ambget.app.ui.feature.wishlist.WishlistViewModel

object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            SplashViewModel(
                sessionManager = ambGetApplication().container.sessionManager,
                userRepository = ambGetApplication().container.userRepository
            )
        }
        initializer {
            LoginViewModel(
                sessionManager = ambGetApplication().container.sessionManager,
                userRepository = ambGetApplication().container.userRepository
            )
        }
        initializer {
            RegisterViewModel(
                userRepository = ambGetApplication().container.userRepository
            )
        }
        initializer {
            ProfileViewModel(
                sessionManager = ambGetApplication().container.sessionManager,
                userRepository = ambGetApplication().container.userRepository
            )
        }
        initializer {
            HomeViewModel(
                productRepository = ambGetApplication().container.productRepository,
                favoriteRepository = ambGetApplication().container.favoriteRepository,
                sessionManager = ambGetApplication().container.sessionManager
            )
        }
        initializer {
            CategoryViewModel(
                productRepository = ambGetApplication().container.productRepository
            )
        }
        initializer {
            CatalogViewModel(
                productRepository = ambGetApplication().container.productRepository,
                favoriteRepository = ambGetApplication().container.favoriteRepository,
                sessionManager = ambGetApplication().container.sessionManager,
                savedStateHandle = createSavedStateHandle()
            )
        }
        initializer {
            SearchViewModel(
                searchRepository = ambGetApplication().container.searchRepository,
                sessionManager = ambGetApplication().container.sessionManager
            )
        }
        initializer {
            ProductDetailViewModel(
                productRepository = ambGetApplication().container.productRepository,
                favoriteRepository = ambGetApplication().container.favoriteRepository,
                cartRepository = ambGetApplication().container.cartRepository,
                sessionManager = ambGetApplication().container.sessionManager,
                savedStateHandle = createSavedStateHandle()
            )
        }
        initializer {
            WishlistViewModel(
                favoriteRepository = ambGetApplication().container.favoriteRepository,
                sessionManager = ambGetApplication().container.sessionManager
            )
        }
        initializer {
            CartViewModel(
                cartRepository = ambGetApplication().container.cartRepository,
                productRepository = ambGetApplication().container.productRepository,
                sessionManager = ambGetApplication().container.sessionManager
            )
        }
        initializer {
            CheckoutViewModel(
                cartRepository = ambGetApplication().container.cartRepository,
                productRepository = ambGetApplication().container.productRepository,
                orderRepository = ambGetApplication().container.orderRepository,
                sessionManager = ambGetApplication().container.sessionManager
            )
        }
        initializer {
            OrderConfirmationViewModel(
                orderRepository = ambGetApplication().container.orderRepository,
                sessionManager = ambGetApplication().container.sessionManager,
                savedStateHandle = createSavedStateHandle()
            )
        }
        initializer {
            OrderHistoryViewModel(
                orderRepository = ambGetApplication().container.orderRepository,
                sessionManager = ambGetApplication().container.sessionManager
            )
        }
        initializer {
            OrderDetailViewModel(
                orderRepository = ambGetApplication().container.orderRepository,
                productRepository = ambGetApplication().container.productRepository,
                sessionManager = ambGetApplication().container.sessionManager,
                savedStateHandle = createSavedStateHandle()
            )
        }
    }
}

fun CreationExtras.ambGetApplication(): AmbGetApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AmbGetApplication)
