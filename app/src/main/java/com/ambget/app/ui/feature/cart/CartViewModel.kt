package com.ambget.app.ui.feature.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.model.CartItemWithProduct
import com.ambget.app.data.repository.CartRepository
import com.ambget.app.data.repository.ProductRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CartItemUiState(
    val cartItemWithProduct: CartItemWithProduct,
    val assetName: String?,
    val subtotal: Long
)

data class CartUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val cartItems: List<CartItemUiState> = emptyList(),
    val subtotal: Long = 0L,
    val otherFees: Long = 0L,
    val total: Long = 0L,
    val userId: Long? = null,
    val snackbarMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CartViewModel(
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _refreshTrigger = MutableStateFlow(0)
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CartUiState> = _refreshTrigger
        .flatMapLatest {
            sessionManager.userId.flatMapLatest { userId ->
                if (userId != null) {
                    cartRepository.getCartItemsWithProductsByUserId(userId)
                        .map { items ->
                            val cartItemUiStates = items.map { item ->
                                val details = productRepository.findProductWithDetailsById(item.product.id)
                                val assetName = details?.images?.sortedBy { it.sortOrder }?.firstOrNull()?.assetName
                                val sub = item.product.price * item.cartItem.quantity
                                CartItemUiState(
                                    cartItemWithProduct = item,
                                    assetName = assetName,
                                    subtotal = sub
                                )
                            }
                            val subtotal = cartItemUiStates.sumOf { it.subtotal }
                            val otherFees = 0L
                            val total = subtotal + otherFees

                            CartUiState(
                                isLoading = false,
                                errorMessage = null,
                                cartItems = cartItemUiStates,
                                subtotal = subtotal,
                                otherFees = otherFees,
                                total = total,
                                userId = userId
                            )
                        }
                } else {
                    flowOf(
                        CartUiState(
                            isLoading = false,
                            errorMessage = null,
                            cartItems = emptyList(),
                            subtotal = 0L,
                            otherFees = 0L,
                            total = 0L,
                            userId = null
                        )
                    )
                }
            }
        }
        .combine(_snackbarMessage) { state, msg ->
            state.copy(snackbarMessage = msg)
        }
        .catch { e ->
            emit(CartUiState(isLoading = false, errorMessage = e.message ?: "Terjadi kesalahan saat memuat keranjang."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CartUiState(isLoading = true)
        )

    fun updateQuantity(productId: Long, quantity: Int) {
        viewModelScope.launch {
            val userId = uiState.value.userId
            if (userId != null) {
                val item = uiState.value.cartItems.find { it.cartItemWithProduct.product.id == productId }
                val stock = item?.cartItemWithProduct?.product?.stock ?: 100
                val clamped = quantity.coerceIn(1, stock)
                cartRepository.updateQuantity(userId, productId, clamped)
            }
        }
    }

    fun removeItem(productId: Long) {
        viewModelScope.launch {
            val userId = uiState.value.userId
            if (userId != null) {
                cartRepository.removeFromCart(userId, productId)
                _snackbarMessage.value = "Produk dihapus dari keranjang"
            }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            val userId = uiState.value.userId
            if (userId != null) {
                cartRepository.clearCart(userId)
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
