package com.ambget.app.ui.feature.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ambget.app.R
import com.ambget.app.ui.AppViewModelProvider
import com.ambget.app.ui.components.EmptyState
import com.ambget.app.ui.components.ErrorState
import com.ambget.app.ui.components.ProductCard
import com.ambget.app.ui.components.formatRupiah
import com.ambget.app.ui.components.getProductImageRes

fun formatPriceRange(min: Long?, max: Long?): String {
    return when {
        min != null && max != null -> "${formatRupiah(min)} - ${formatRupiah(max)}"
        min != null -> ">= ${formatRupiah(min)}"
        max != null -> "<= ${formatRupiah(max)}"
        else -> "Harga"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    categoryId: String?,
    query: String?,
    onBack: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    viewModel: CatalogViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // App Bar
            TopAppBar(
                title = {
                    Text(
                        text = "Katalog Produk",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                uiState.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                    ) {
                        ErrorState(
                            message = uiState.errorMessage!!,
                            onRetry = viewModel::retry
                        )
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Header info, Chips & Filter button (Full width)
                        item(span = { GridItemSpan(2) }) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${uiState.products.size} Produk",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    OutlinedButton(
                                        onClick = viewModel::openFilterSheet,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_filter),
                                            contentDescription = "Filter & Urutkan",
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Filter & Urutkan",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }

                                if (uiState.categoryName != null ||
                                    (uiState.query != null && uiState.query!!.isNotBlank()) ||
                                    uiState.minPrice != null ||
                                    uiState.maxPrice != null ||
                                    uiState.compatibilityName != null ||
                                    uiState.sortName != null
                                ) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (uiState.categoryName != null) {
                                            InputChip(
                                                selected = true,
                                                onClick = { viewModel.removeCategoryFilter() },
                                                label = { Text(uiState.categoryName!!) },
                                                trailingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Hapus filter kategori",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            )
                                        }
                                        if (uiState.query != null && uiState.query!!.isNotBlank()) {
                                            InputChip(
                                                selected = true,
                                                onClick = { viewModel.removeQueryFilter() },
                                                label = { Text("Pencarian: ${uiState.query}") },
                                                trailingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Hapus filter pencarian",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            )
                                        }
                                        if (uiState.minPrice != null || uiState.maxPrice != null) {
                                            InputChip(
                                                selected = true,
                                                onClick = { viewModel.removePriceFilter() },
                                                label = { Text(formatPriceRange(uiState.minPrice, uiState.maxPrice)) },
                                                trailingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Hapus filter harga",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            )
                                        }
                                        if (uiState.compatibilityName != null) {
                                            InputChip(
                                                selected = true,
                                                onClick = { viewModel.removeCompatibilityFilter() },
                                                label = { Text(uiState.compatibilityName!!) },
                                                trailingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Hapus filter kompatibilitas",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            )
                                        }
                                        if (uiState.sortName != null) {
                                            InputChip(
                                                selected = true,
                                                onClick = { viewModel.removeSortFilter() },
                                                label = { Text(uiState.sortName!!) },
                                                trailingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Hapus urutan",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }

                        if (uiState.products.isEmpty()) {
                            item(span = { GridItemSpan(2) }) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    EmptyState(
                                        message = "Produk tidak ditemukan",
                                        title = "Tidak ada produk",
                                        onActionClick = null
                                    )
                                }
                            }
                        } else {
                            // Product Items
                            items(
                                items = uiState.products,
                                key = { "catalog_${it.product.id}" }
                            ) { itemState ->
                                ProductCard(
                                    name = itemState.product.name,
                                    price = itemState.product.price,
                                    imageRes = getProductImageRes(itemState.assetName),
                                    isFavorite = itemState.isFavorite,
                                    onClick = { onNavigateToDetail(itemState.product.id.toString()) },
                                    onFavoriteClick = { viewModel.toggleFavorite(itemState.product.id) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }

        // Modal Bottom Sheet for Filter & Urutkan (P-08)
        if (uiState.isFilterSheetOpen) {
            ModalBottomSheet(
                onDismissRequest = viewModel::closeFilterSheet,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f)
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Filter & Urutkan",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    HorizontalDivider()

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 1. Urutkan
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Urutkan",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            val sortOptions = listOf(
                                null to "Paling Relevan",
                                "PRICE_ASC" to "Harga Terendah",
                                "PRICE_DESC" to "Harga Tertinggi",
                                "NAME_ASC" to "Nama A-Z",
                                "NEWEST" to "Terbaru"
                            )
                            sortOptions.forEach { (key, label) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.updateDraftSort(key) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = uiState.draftSortBy == key,
                                        onClick = { viewModel.updateDraftSort(key) }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = label, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        HorizontalDivider()

                        // 2. Kategori
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Kategori",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uiState.categories.forEach { cat ->
                                    val isSelected = uiState.draftCategoryId == cat.id.toString()
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.updateDraftCategory(if (isSelected) null else cat.id.toString())
                                        },
                                        label = { Text(cat.name) }
                                    )
                                }
                            }
                        }

                        HorizontalDivider()

                        // 3. Rentang Harga
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Rentang Harga",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = uiState.draftMinPrice,
                                    onValueChange = viewModel::updateDraftMinPrice,
                                    label = { Text("Harga Minimum") },
                                    placeholder = { Text("0") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = uiState.draftMaxPrice,
                                    onValueChange = viewModel::updateDraftMaxPrice,
                                    label = { Text("Harga Maksimum") },
                                    placeholder = { Text("500000") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                            if (uiState.filterError != null) {
                                Text(
                                    text = uiState.filterError!!,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        HorizontalDivider()

                        // 4. Kompatibilitas
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Kompatibilitas",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            uiState.compatibilities.forEach { comp ->
                                val isSelected = uiState.draftCompatibilityId == comp.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.updateDraftCompatibility(if (isSelected) null else comp.id)
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.updateDraftCompatibility(if (isSelected) null else comp.id)
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = comp.name, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    // Bottom Action Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = viewModel::resetDraftFilters,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Text(text = "RESET", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = viewModel::applyFilters,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary
                            )
                        ) {
                            Text(text = "TERAPKAN", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
