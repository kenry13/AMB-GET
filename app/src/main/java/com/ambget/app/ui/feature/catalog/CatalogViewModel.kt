package com.ambget.app.ui.feature.catalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.entity.ProductEntity
import com.ambget.app.data.repository.FavoriteRepository
import com.ambget.app.data.repository.ProductRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CatalogItemState(
    val product: ProductEntity,
    val assetName: String?,
    val isFavorite: Boolean
)

data class CatalogUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val query: String? = null,
    val products: List<CatalogItemState> = emptyList(),
    val favoriteProductIds: Set<Long> = emptySet()
)

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModel(
    private val productRepository: ProductRepository,
    private val favoriteRepository: FavoriteRepository,
    private val sessionManager: SessionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val initialCategoryId: String? = savedStateHandle["categoryId"]
    private val initialQuery: String? = savedStateHandle["query"]

    private val _categoryId = MutableStateFlow(initialCategoryId)
    private val _query = MutableStateFlow(initialQuery)
    private val _refreshTrigger = MutableStateFlow(0)

    fun removeCategoryFilter() {
        _categoryId.value = null
    }

    fun removeQueryFilter() {
        _query.value = null
    }

    val uiState: StateFlow<CatalogUiState> = combine(
        _categoryId,
        _query,
        _refreshTrigger
    ) { catId, q, _ -> Pair(catId, q) }
        .flatMapLatest { (catId, q) ->
            sessionManager.userId.flatMapLatest { userId ->
                val favoritesFlow: Flow<Set<Long>> = if (userId != null) {
                    favoriteRepository.getFavoritesByUserId(userId)
                        .map { favs -> favs.map { it.productId }.toSet() }
                } else {
                    flowOf(emptySet())
                }

                val longCatId = catId?.toLongOrNull()

                combine(
                    productRepository.getAllCategories(),
                    productRepository.getProductsFilteredWithImage(
                        categoryId = longCatId,
                        query = q,
                        minPrice = null,
                        maxPrice = null,
                        compatibilityId = null,
                        sortBy = null
                    ),
                    favoritesFlow
                ) { categories, productsWithImage, favoriteIds ->
                    val categoryName = categories.find { it.id.toString() == catId }?.name
                    CatalogUiState(
                        isLoading = false,
                        errorMessage = null,
                        categoryId = catId,
                        categoryName = categoryName,
                        query = q,
                        products = productsWithImage.map {
                            CatalogItemState(
                                product = it.product,
                                assetName = it.assetName,
                                isFavorite = favoriteIds.contains(it.product.id)
                            )
                        },
                        favoriteProductIds = favoriteIds
                    )
                }
            }
        }
        .catch { e ->
            emit(CatalogUiState(isLoading = false, errorMessage = e.message ?: "Terjadi kesalahan saat memuat katalog."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CatalogUiState(isLoading = true)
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
