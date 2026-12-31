package com.ambget.app.ui.feature.wishlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.entity.FavoriteEntity
import com.ambget.app.data.local.entity.ProductEntity
import com.ambget.app.data.repository.FavoriteRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class WishlistItemState(
    val product: ProductEntity,
    val assetName: String?,
    val isFavorite: Boolean = true
)

data class WishlistUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val wishlistItems: List<WishlistItemState> = emptyList(),
    val userId: Long? = null,
    val snackbarMessage: String? = null,
    val lastRemovedFavorite: FavoriteEntity? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class WishlistViewModel(
    private val favoriteRepository: FavoriteRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _refreshTrigger = MutableStateFlow(0)
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    private val _lastRemovedFavorite = MutableStateFlow<FavoriteEntity?>(null)

    val uiState: StateFlow<WishlistUiState> = _refreshTrigger
        .flatMapLatest {
            sessionManager.userId.flatMapLatest { userId ->
                if (userId != null) {
                    favoriteRepository.getFavoriteProductsWithImageByUserId(userId)
                        .map { productsWithImage ->
                            WishlistUiState(
                                isLoading = false,
                                errorMessage = null,
                                wishlistItems = productsWithImage.map {
                                    WishlistItemState(
                                        product = it.product,
                                        assetName = it.assetName,
                                        isFavorite = true
                                    )
                                },
                                userId = userId
                            )
                        }
                } else {
                    flowOf(
                        WishlistUiState(
                            isLoading = false,
                            errorMessage = null,
                            wishlistItems = emptyList(),
                            userId = null
                        )
                    )
                }
            }
        }
        .combine(_snackbarMessage) { state, msg ->
            state.copy(snackbarMessage = msg)
        }
        .combine(_lastRemovedFavorite) { state, removed ->
            state.copy(lastRemovedFavorite = removed)
        }
        .catch { e ->
            emit(WishlistUiState(isLoading = false, errorMessage = e.message ?: "Terjadi kesalahan saat memuat produk favorit."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WishlistUiState(isLoading = true)
        )

    fun toggleFavorite(productId: Long) {
        viewModelScope.launch {
            val userId = uiState.value.userId
            if (userId != null) {
                val favoriteEntity = favoriteRepository.findFavorite(userId, productId)
                if (favoriteEntity != null) {
                    _lastRemovedFavorite.value = favoriteEntity
                    favoriteRepository.removeFavorite(userId, productId)
                    _snackbarMessage.value = "Produk dihapus dari favorit"
                }
            }
        }
    }

    fun undoRemoveFavorite() {
        viewModelScope.launch {
            val removed = _lastRemovedFavorite.value
            if (removed != null) {
                favoriteRepository.addFavorite(removed.userId, removed.productId, removed.createdAt)
                _lastRemovedFavorite.value = null
                _snackbarMessage.value = "Favorit dipulihkan"
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun retry() {
        _refreshTrigger.value += 1
    }
}
