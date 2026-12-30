package com.ambget.app.ui.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ambget.app.R
import com.ambget.app.data.local.entity.CategoryEntity
import com.ambget.app.ui.AppViewModelProvider
import com.ambget.app.ui.components.EmptyState
import com.ambget.app.ui.components.ErrorState
import com.ambget.app.ui.components.ProductCard
import com.ambget.app.ui.components.getCategoryIconRes
import com.ambget.app.ui.components.getProductImageRes
import com.ambget.app.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    onNavigateToSearch: () -> Unit,
    onNavigateToCategory: () -> Unit,
    onNavigateToCatalog: (String?, String?) -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToCart: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            uiState.errorMessage != null -> {
                ErrorState(
                    message = uiState.errorMessage!!,
                    onRetry = viewModel::retry
                )
            }
            uiState.categories.isEmpty() && uiState.recommendedProducts.isEmpty() && uiState.latestProducts.isEmpty() -> {
                EmptyState(
                    message = "Belum ada produk atau kategori tersedia.",
                    onActionClick = viewModel::retry
                )
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // App Bar (Full Width)
                    item(span = { GridItemSpan(2) }) {
                        HomeTopBar(onNavigateToCart = onNavigateToCart)
                    }

                    // Search Bar (Full Width)
                    item(span = { GridItemSpan(2) }) {
                        HomeSearchBar(onClick = onNavigateToSearch)
                    }

                    // Banner Promo (Full Width)
                    item(span = { GridItemSpan(2) }) {
                        HomePromoBanner()
                    }

                    // Categories Horizontal Row (Full Width)
                    item(span = { GridItemSpan(2) }) {
                        HomeCategorySection(
                            categories = uiState.categories,
                            onCategoryClick = { catId -> onNavigateToCatalog(catId, null) },
                            onSeeAllClick = onNavigateToCategory
                        )
                    }

                    // Recommended Products Header (Full Width)
                    item(span = { GridItemSpan(2) }) {
                        HomeSectionHeader(
                            title = "Produk Rekomendasi",
                            actionText = "Lihat Semua",
                            onActionClick = { onNavigateToCatalog(null, null) }
                        )
                    }

                    // Recommended Products Items
                    items(
                        items = uiState.recommendedProducts,
                        key = { "rec_${it.product.id}" }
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

                    // Latest Products Header (Full Width)
                    item(span = { GridItemSpan(2) }) {
                        Spacer(modifier = Modifier.height(8.dp))
                        HomeSectionHeader(
                            title = "Produk Terbaru",
                            actionText = null,
                            onActionClick = null
                        )
                    }

                    // Latest Products Items
                    items(
                        items = uiState.latestProducts,
                        key = { "latest_${it.product.id}" }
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

@Composable
private fun HomeTopBar(
    onNavigateToCart: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_ambget),
                    contentDescription = "Logo AMB`GET",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "AMB`GET",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
        IconButton(onClick = onNavigateToCart) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "Keranjang Belanja",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun HomeSearchBar(
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Cari",
                tint = TextSecondary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Cari aksesori HP...",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun HomePromoBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.banner_promo),
            contentDescription = "Banner Promo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun HomeCategorySection(
    categories: List<CategoryEntity>,
    onCategoryClick: (String) -> Unit,
    onSeeAllClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kategori Produk",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = onSeeAllClick) {
                Text(
                    text = "Lihat Semua",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
        ) {
            items(categories, key = { it.id }) { category ->
                Column(
                    modifier = Modifier
                        .width(72.dp)
                        .clickable { onCategoryClick(category.id.toString()) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                painter = painterResource(id = getCategoryIconRes(category.iconName)),
                                contentDescription = category.name,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    actionText: String?,
    onActionClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionText != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
