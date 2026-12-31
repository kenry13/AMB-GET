package com.ambget.app.ui.feature.confirmation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.repository.OrderRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class OrderConfirmationUiState(
    val isLoading: Boolean = true,
    val orderNumber: String = "",
    val totalAmount: Long = 0L,
    val errorMessage: String? = null,
    val isNotFound: Boolean = false
)

class OrderConfirmationViewModel(
    private val orderRepository: OrderRepository,
    private val sessionManager: SessionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val orderIdStr: String? = savedStateHandle["orderId"]
    private val orderId: Long = orderIdStr?.toLongOrNull() ?: 0L

    private val _uiState = MutableStateFlow(OrderConfirmationUiState())
    val uiState: StateFlow<OrderConfirmationUiState> = _uiState.asStateFlow()

    init {
        loadOrder()
    }

    fun loadOrder() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isNotFound = false) }
            val userId = sessionManager.userId.first() ?: 0L
            if (userId == 0L) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Sesi pengguna tidak ditemukan.") }
                return@launch
            }

            orderRepository.getOrderById(orderId, userId)
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Gagal memuat pesanan.") }
                }
                .collect { order ->
                    if (order == null) {
                        _uiState.update { it.copy(isLoading = false, isNotFound = true) }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                orderNumber = order.orderNumber,
                                totalAmount = order.total,
                                isNotFound = false
                            )
                        }
                    }
                }
        }
    }
}
