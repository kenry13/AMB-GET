package com.ambget.app.ui.feature.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.model.CartItemWithProduct
import com.ambget.app.data.repository.CartRepository
import com.ambget.app.data.repository.OrderRepository
import com.ambget.app.data.repository.ProductRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CheckoutItemUiState(
    val cartItemWithProduct: CartItemWithProduct,
    val assetName: String?,
    val subtotal: Long
)

data class CheckoutUiState(
    val isLoading: Boolean = true,
    val cartItems: List<CheckoutItemUiState> = emptyList(),
    val totalAmount: Long = 0L,
    val recipientName: String = "",
    val recipientPhone: String = "",
    val address: String = "",
    val paymentMethod: String = "Transfer Bank (Simulasi)",
    val errorMessage: String? = null,
    val snackbarMessage: String? = null,
    val isSubmitting: Boolean = false
)

class CheckoutViewModel(
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository,
    private val orderRepository: OrderRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    init {
        loadCart()
    }

    private fun loadCart() {
        viewModelScope.launch {
            val userId = sessionManager.userId.first() ?: 0L
            if (userId == 0L) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Sesi pengguna tidak ditemukan.") }
                return@launch
            }
            cartRepository.getCartItemsWithProductsByUserId(userId)
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Gagal memuat keranjang") }
                }
                .collect { items ->
                    val checkoutItems = items.map { item ->
                        val details = productRepository.findProductWithDetailsById(item.product.id)
                        val assetName = details?.images?.sortedBy { it.sortOrder }?.firstOrNull()?.assetName
                        val subtotal = item.product.price * item.cartItem.quantity
                        CheckoutItemUiState(
                            cartItemWithProduct = item,
                            assetName = assetName,
                            subtotal = subtotal
                        )
                    }
                    val total = checkoutItems.sumOf { it.subtotal }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            cartItems = checkoutItems,
                            totalAmount = total
                        )
                    }
                }
        }
    }

    fun updateRecipientName(name: String) {
        _uiState.update { it.copy(recipientName = name) }
    }

    fun updateRecipientPhone(phone: String) {
        _uiState.update { it.copy(recipientPhone = phone) }
    }

    fun updateAddress(address: String) {
        _uiState.update { it.copy(address = address) }
    }

    fun updatePaymentMethod(method: String) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun submitOrder(onSuccess: (Long) -> Unit) {
        val currentState = _uiState.value
        if (currentState.isSubmitting) return

        if (currentState.recipientName.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "Nama penerima wajib diisi.") }
            return
        }
        if (currentState.recipientPhone.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "Nomor ponsel wajib diisi.") }
            return
        }
        if (currentState.address.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "Alamat lengkap wajib diisi.") }
            return
        }
        if (currentState.cartItems.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "Keranjang belanja kosong.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val userId = sessionManager.userId.first() ?: 0L
            if (userId == 0L) {
                _uiState.update { it.copy(isSubmitting = false, snackbarMessage = "Sesi tidak valid.") }
                return@launch
            }

            val result = orderRepository.createOrder(
                userId = userId,
                recipientName = currentState.recipientName.trim(),
                recipientPhone = currentState.recipientPhone.trim(),
                address = currentState.address.trim(),
                paymentMethod = currentState.paymentMethod
            )

            _uiState.update { it.copy(isSubmitting = false) }

            result.fold(
                onSuccess = { orderId ->
                    onSuccess(orderId)
                },
                onFailure = { error ->
                    _uiState.update { it.copy(snackbarMessage = error.message ?: "Gagal membuat pesanan.") }
                }
            )
        }
    }
}
