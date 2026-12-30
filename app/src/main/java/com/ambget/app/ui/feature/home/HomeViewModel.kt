package com.ambget.app.ui.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.entity.CategoryEntity
import com.ambget.app.data.local.entity.ProductEntity
import com.ambget.app.data.repository.FavoriteRepository
import com.ambget.app.data.repository.ProductRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProductItemState(
    val product: ProductEntity,
    val assetName: String?,
    val isFavorite: Boolean
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val categories: List<CategoryEntity> = emptyList(),
    val recommendedProducts: List<ProductItemState> = emptyList(),
    val latestProducts: List<ProductItemState> = emptyList(),
    val favoriteProductIds: Set<Long> = emptySet(),
    val userId: Long? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val productRepository: ProductRepository,
    private val favoriteRepository: FavoriteRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _refreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = _refreshTrigger
        .flatMapLatest {
            sessionManager.userId.flatMapLatest { userId ->
                val favoritesFlow: Flow<Set<Long>> = if (userId != null) {
                    favoriteRepository.getFavoritesByUserId(userId)
                        .map { favs -> favs.map { it.productId }.toSet() }
                } else {
                    flowOf(emptySet())
                }

                combine(
                    productRepository.getAllCategories(),
                    productRepository.getRecommendedProductsWithImage(),
                    productRepository.getLatestProductsWithImage(10),
                    favoritesFlow
                ) { categories, recommended, latest, favoriteIds ->
                    HomeUiState(
                        isLoading = false,
                        errorMessage = null,
                        categories = categories,
                        recommendedProducts = recommended.map { ProductItemState(it.product, it.assetName, favoriteIds.contains(it.product.id)) },
                        latestProducts = latest.map { ProductItemState(it.product, it.assetName, favoriteIds.contains(it.product.id)) },
                        favoriteProductIds = favoriteIds,
                        userId = userId
                    )
                }
            }
        }
        .catch { e ->
            emit(HomeUiState(isLoading = false, errorMessage = e.message ?: "Terjadi kesalahan saat memuat data."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HomeUiState(isLoading = true)
        )

    fun toggleFavorite(productId: Long) {
        viewModelScope.launch {
            val userId = sessionManager.userId.first()
            if (userId != null) {
                val isFav = uiState.value.favoriteProductIds.contains(productId)
                if (isFav) {
                    favoriteRepository.removeFavorite(userId, productId)
                } else {
                    favoriteRepository.addFavorite(userId, productId)
                }
            }
        }
    }

    fun retry() {
        _refreshTrigger.value += 1
    }
}
