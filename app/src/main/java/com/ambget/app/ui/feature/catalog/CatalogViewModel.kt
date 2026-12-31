package com.ambget.app.ui.feature.catalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambget.app.data.local.entity.CategoryEntity
import com.ambget.app.data.local.entity.CompatibilityEntity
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
    val minPrice: Long? = null,
    val maxPrice: Long? = null,
    val compatibilityId: Long? = null,
    val compatibilityName: String? = null,
    val sortBy: String? = null,
    val sortName: String? = null,
    val products: List<CatalogItemState> = emptyList(),
    val favoriteProductIds: Set<Long> = emptySet(),
    val isFilterSheetOpen: Boolean = false,
    val draftCategoryId: String? = null,
    val draftMinPrice: String = "",
    val draftMaxPrice: String = "",
    val draftCompatibilityId: Long? = null,
    val draftSortBy: String? = null,
    val filterError: String? = null,
    val categories: List<CategoryEntity> = emptyList(),
    val compatibilities: List<CompatibilityEntity> = emptyList()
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
    private val _minPrice = MutableStateFlow<Long?>(null)
    private val _maxPrice = MutableStateFlow<Long?>(null)
    private val _compatibilityId = MutableStateFlow<Long?>(null)
    private val _sortBy = MutableStateFlow<String?>(null)
    private val _refreshTrigger = MutableStateFlow(0)

    // Sheet and draft states
    private val _isFilterSheetOpen = MutableStateFlow(false)
    private val _draftCategoryId = MutableStateFlow<String?>(null)
    private val _draftMinPrice = MutableStateFlow("")
    private val _draftMaxPrice = MutableStateFlow("")
    private val _draftCompatibilityId = MutableStateFlow<Long?>(null)
    private val _draftSortBy = MutableStateFlow<String?>(null)
    private val _filterError = MutableStateFlow<String?>(null)

    fun openFilterSheet() {
        _draftCategoryId.value = _categoryId.value
        _draftMinPrice.value = _minPrice.value?.toString() ?: ""
        _draftMaxPrice.value = _maxPrice.value?.toString() ?: ""
        _draftCompatibilityId.value = _compatibilityId.value
        _draftSortBy.value = _sortBy.value
        _filterError.value = null
        _isFilterSheetOpen.value = true
    }

    fun closeFilterSheet() {
        _isFilterSheetOpen.value = false
    }

    fun updateDraftSort(sortBy: String?) {
        _draftSortBy.value = sortBy
    }

    fun updateDraftCategory(catId: String?) {
        _draftCategoryId.value = catId
    }

    fun updateDraftMinPrice(min: String) {
        _draftMinPrice.value = min
        _filterError.value = null
    }

    fun updateDraftMaxPrice(max: String) {
        _draftMaxPrice.value = max
        _filterError.value = null
    }

    fun updateDraftCompatibility(compId: Long?) {
        _draftCompatibilityId.value = compId
    }

    fun applyFilters() {
        val min = _draftMinPrice.value.toLongOrNull()
        val max = _draftMaxPrice.value.toLongOrNull()
        if (min != null && max != null && min > max) {
            _filterError.value = "Harga minimum tidak boleh melebihi maksimum"
            return
        }
        _filterError.value = null
        _categoryId.value = _draftCategoryId.value
        _minPrice.value = min
        _maxPrice.value = max
        _compatibilityId.value = _draftCompatibilityId.value
        _sortBy.value = _draftSortBy.value
        _isFilterSheetOpen.value = false
    }

    fun resetDraftFilters() {
        _draftCategoryId.value = null
        _draftMinPrice.value = ""
        _draftMaxPrice.value = ""
        _draftCompatibilityId.value = null
        _draftSortBy.value = null
        _filterError.value = null
    }

    fun removeCategoryFilter() {
        _categoryId.value = null
    }

    fun removeQueryFilter() {
        _query.value = null
    }

    fun removePriceFilter() {
        _minPrice.value = null
        _maxPrice.value = null
    }

    fun removeCompatibilityFilter() {
        _compatibilityId.value = null
    }

    fun removeSortFilter() {
        _sortBy.value = null
    }

    private val appliedParamsFlow = combine(
        _categoryId,
        _query,
        _minPrice,
        _maxPrice
    ) { catId, q, minP, maxP ->
        Quadruple(catId, q, minP, maxP)
    }.combine(
        combine(_compatibilityId, _sortBy, _refreshTrigger) { compId, sort, ref ->
            Triple(compId, sort, ref)
        }
    ) { p1, p2 ->
        FilteredParams(
            categoryId = p1.first,
            query = p1.second,
            minPrice = p1.third,
            maxPrice = p1.fourth,
            compatibilityId = p2.first,
            sortBy = p2.second,
            refresh = p2.third
        )
    }

    private val sheetStateFlow = combine(
        _isFilterSheetOpen,
        _draftCategoryId,
        _draftMinPrice,
        _draftMaxPrice
    ) { isOpen, dCat, dMin, dMax ->
        SheetStatePart1(isOpen, dCat, dMin, dMax)
    }.combine(
        combine(_draftCompatibilityId, _draftSortBy, _filterError) { dComp, dSort, err ->
            SheetStatePart2(dComp, dSort, err)
        }
    ) { s1, s2 ->
        SheetStateCombined(
            isOpen = s1.isOpen,
            draftCategoryId = s1.draftCategoryId,
            draftMinPrice = s1.draftMinPrice,
            draftMaxPrice = s1.draftMaxPrice,
            draftCompatibilityId = s2.draftCompatibilityId,
            draftSortBy = s2.draftSortBy,
            filterError = s2.filterError
        )
    }

    val uiState: StateFlow<CatalogUiState> = combine(
        appliedParamsFlow,
        sheetStateFlow
    ) { params, sheet ->
        Pair(params, sheet)
    }.flatMapLatest { (params, sheet) ->
        sessionManager.userId.flatMapLatest { userId ->
            val favoritesFlow: Flow<Set<Long>> = if (userId != null) {
                favoriteRepository.getFavoritesByUserId(userId)
                    .map { favs -> favs.map { it.productId }.toSet() }
            } else {
                flowOf(emptySet())
            }

            val longCatId = params.categoryId?.toLongOrNull()

            combine(
                productRepository.getAllCategories(),
                productRepository.getAllCompatibilities(),
                productRepository.getProductsFilteredWithImage(
                    categoryId = longCatId,
                    query = params.query,
                    minPrice = params.minPrice,
                    maxPrice = params.maxPrice,
                    compatibilityId = params.compatibilityId,
                    sortBy = params.sortBy
                ),
                favoritesFlow
            ) { categories, compatibilities, productsWithImage, favoriteIds ->
                val categoryName = categories.find { it.id.toString() == params.categoryId }?.name
                val compatibilityName = compatibilities.find { it.id == params.compatibilityId }?.name
                val sortName = when (params.sortBy) {
                    "PRICE_ASC" -> "Harga Terendah"
                    "PRICE_DESC" -> "Harga Tertinggi"
                    "NAME_ASC" -> "Nama A-Z"
                    "NEWEST" -> "Terbaru"
                    else -> null
                }

                CatalogUiState(
                    isLoading = false,
                    errorMessage = null,
                    categoryId = params.categoryId,
                    categoryName = categoryName,
                    query = params.query,
                    minPrice = params.minPrice,
                    maxPrice = params.maxPrice,
                    compatibilityId = params.compatibilityId,
                    compatibilityName = compatibilityName,
                    sortBy = params.sortBy,
                    sortName = sortName,
                    products = productsWithImage.map {
                        CatalogItemState(
                            product = it.product,
                            assetName = it.assetName,
                            isFavorite = favoriteIds.contains(it.product.id)
                        )
                    },
                    favoriteProductIds = favoriteIds,
                    isFilterSheetOpen = sheet.isOpen,
                    draftCategoryId = sheet.draftCategoryId,
                    draftMinPrice = sheet.draftMinPrice,
                    draftMaxPrice = sheet.draftMaxPrice,
                    draftCompatibilityId = sheet.draftCompatibilityId,
                    draftSortBy = sheet.draftSortBy,
                    filterError = sheet.filterError,
                    categories = categories,
                    compatibilities = compatibilities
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

data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

data class FilteredParams(
    val categoryId: String?,
    val query: String?,
    val minPrice: Long?,
    val maxPrice: Long?,
    val compatibilityId: Long?,
    val sortBy: String?,
    val refresh: Int
)

data class SheetStatePart1(
    val isOpen: Boolean,
    val draftCategoryId: String?,
    val draftMinPrice: String,
    val draftMaxPrice: String
)

data class SheetStatePart2(
    val draftCompatibilityId: Long?,
    val draftSortBy: String?,
    val filterError: String?
)

data class SheetStateCombined(
    val isOpen: Boolean,
    val draftCategoryId: String?,
    val draftMinPrice: String,
    val draftMaxPrice: String,
    val draftCompatibilityId: Long?,
    val draftSortBy: String?,
    val filterError: String?
)
