package com.ambget.app.ui.feature.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.model.ProductWithDetails
import com.ambget.app.data.repository.CartRepository
import com.ambget.app.data.repository.FavoriteRepository
import com.ambget.app.data.repository.ProductRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProductDetailUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val productWithDetails: ProductWithDetails? = null,
    val isFavorite: Boolean = false,
    val quantity: Int = 1,
    val userId: Long? = null,
    val snackbarMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProductDetailViewModel(
    private val productRepository: ProductRepository,
    private val favoriteRepository: FavoriteRepository,
    private val cartRepository: CartRepository,
    private val sessionManager: SessionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val productIdStr: String? = savedStateHandle["productId"]
    private val productId: Long = productIdStr?.toLongOrNull() ?: 0L

    private val _refreshTrigger = MutableStateFlow(0)
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    private val _quantity = MutableStateFlow(1)

    val uiState: StateFlow<ProductDetailUiState> = _refreshTrigger
        .flatMapLatest {
            sessionManager.userId.flatMapLatest { userId ->
                val favoriteFlow = if (userId != null) {
                    favoriteRepository.isFavorite(userId, productId)
                } else {
                    flowOf(false)
                }

                combine(
                    productRepository.getProductWithDetailsById(productId),
                    favoriteFlow,
                    _quantity,
                    _snackbarMessage
                ) { productDetails, isFav, qty, snackbarMsg ->
                    val stock = productDetails?.product?.stock ?: 0
                    val clampedQty = when {
                        stock == 0 -> 0
                        qty > stock -> stock
                        qty < 1 -> 1
                        else -> qty
                    }
                    ProductDetailUiState(
                        isLoading = false,
                        errorMessage = null,
                        productWithDetails = productDetails,
                        isFavorite = isFav,
                        quantity = clampedQty,
                        userId = userId,
                        snackbarMessage = snackbarMsg
                    )
                }
            }
        }
        .catch { e ->
            emit(ProductDetailUiState(isLoading = false, errorMessage = e.message ?: "Terjadi kesalahan saat memuat produk."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProductDetailUiState(isLoading = true)
        )

    fun setQuantity(qty: Int) {
        val stock = uiState.value.productWithDetails?.product?.stock ?: 0
        if (stock > 0) {
            val clamped = qty.coerceIn(1, stock)
            _quantity.value = clamped
        }
    }

    fun incrementQuantity() {
        val current = _quantity.value
        val stock = uiState.value.productWithDetails?.product?.stock ?: 0
        if (current < stock) {
            _quantity.value = current + 1
        }
    }

    fun decrementQuantity() {
        val current = _quantity.value
        if (current > 1) {
            _quantity.value = current - 1
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val userId = uiState.value.userId
            if (userId != null) {
                val isFav = uiState.value.isFavorite
                if (isFav) {
                    favoriteRepository.removeFavorite(userId, productId)
                } else {
                    favoriteRepository.addFavorite(userId, productId)
                }
            } else {
                _snackbarMessage.value = "Silakan masuk terlebih dahulu untuk menggunakan fitur favorit."
            }
        }
    }

    fun addToCart() {
        viewModelScope.launch {
            val userId = uiState.value.userId
            if (userId != null) {
                val productDetails = uiState.value.productWithDetails
                if (productDetails != null) {
                    val product = productDetails.product
                    val qty = uiState.value.quantity
                    val (_, msg) = cartRepository.addToCart(userId, product.id, qty, product.stock)
                    _snackbarMessage.value = msg
                }
            } else {
                _snackbarMessage.value = "Silakan masuk terlebih dahulu untuk menambahkan produk ke keranjang."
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
