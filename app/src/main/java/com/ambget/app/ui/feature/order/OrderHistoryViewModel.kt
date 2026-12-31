package com.ambget.app.ui.feature.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.model.OrderWithItems
import com.ambget.app.data.repository.OrderRepository
import com.ambget.app.data.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class OrderHistoryUiState(
    val isLoading: Boolean = true,
    val orders: List<OrderWithItems> = emptyList(),
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class OrderHistoryViewModel(
    private val orderRepository: OrderRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderHistoryUiState())
    val uiState: StateFlow<OrderHistoryUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
    }

    fun loadOrders() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            sessionManager.userId
                .filterNotNull()
                .flatMapLatest { userId ->
                    orderRepository.getOrdersWithItemsByUserId(userId)
                }
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Gagal memuat riwayat pesanan."
                        )
                    }
                }
                .collect { orders ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            orders = orders,
                            errorMessage = null
                        )
                    }
                }
        }
    }
}
