package com.ambget.app.ui.feature.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.entity.CategoryEntity
import com.ambget.app.data.repository.ProductRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

data class CategoryUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val categories: List<CategoryEntity> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _refreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<CategoryUiState> = _refreshTrigger
        .flatMapLatest {
            productRepository.getAllCategories()
                .map { categories ->
                    CategoryUiState(
                        isLoading = false,
                        errorMessage = null,
                        categories = categories
                    )
                }
        }
        .catch { e ->
            emit(CategoryUiState(isLoading = false, errorMessage = e.message ?: "Gagal memuat kategori."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CategoryUiState(isLoading = true)
        )

    fun retry() {
        _refreshTrigger.value += 1
    }
}
