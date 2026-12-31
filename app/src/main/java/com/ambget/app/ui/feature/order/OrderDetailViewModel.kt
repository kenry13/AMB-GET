package com.ambget.app.ui.feature.order

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.entity.OrderEntity
import com.ambget.app.data.local.entity.OrderItemEntity
import com.ambget.app.data.repository.OrderRepository
import com.ambget.app.data.repository.ProductRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class OrderItemDisplayState(
    val item: OrderItemEntity,
    val assetName: String?
)

data class OrderDetailUiState(
    val isLoading: Boolean = true,
    val order: OrderEntity? = null,
    val items: List<OrderItemDisplayState> = emptyList(),
    val errorMessage: String? = null,
    val isNotFound: Boolean = false
)

class OrderDetailViewModel(
    private val orderRepository: OrderRepository,
    private val productRepository: ProductRepository,
    private val sessionManager: SessionManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val orderIdStr: String? = savedStateHandle["orderId"]
    private val orderId: Long = orderIdStr?.toLongOrNull() ?: 0L

    private val _uiState = MutableStateFlow(OrderDetailUiState())
    val uiState: StateFlow<OrderDetailUiState> = _uiState.asStateFlow()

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

            orderRepository.getOrderWithItemsById(orderId, userId)
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Gagal memuat rincian pesanan."
                        )
                    }
                }
                .collect { orderWithItems ->
                    if (orderWithItems == null) {
                        _uiState.update { it.copy(isLoading = false, isNotFound = true) }
                    } else {
                        val itemDisplayStates = orderWithItems.items.map { item ->
                            val assetName = productRepository.getPrimaryImageForProduct(item.productId)
                            OrderItemDisplayState(item = item, assetName = assetName)
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                order = orderWithItems.order,
                                items = itemDisplayStates,
                                isNotFound = false,
                                errorMessage = null
                            )
                        }
                    }
                }
        }
    }
}
