package com.ambget.app.ui.feature.wishlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ambget.app.ui.AppViewModelProvider
import com.ambget.app.ui.components.EmptyState
import com.ambget.app.ui.components.ErrorState
import com.ambget.app.ui.components.ProductCard
import com.ambget.app.ui.components.getProductImageRes

@Composable
fun WishlistScreen(
    onNavigateToDetail: (String) -> Unit,
    onNavigateToHome: () -> Unit = {},
    viewModel: WishlistViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            val hasUndo = uiState.lastRemovedFavorite != null && msg.contains("dihapus")
            val result = snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = if (hasUndo) "Urungkan" else null
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoRemoveFavorite()
            }
            viewModel.clearSnackbar()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                uiState.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        ErrorState(
                            message = uiState.errorMessage!!,
                            onRetry = viewModel::retry
                        )
                    }
                }
                uiState.wishlistItems.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(
                            title = "Belum ada produk favorit",
                            message = "Produk yang kamu simpan akan muncul di sini.",
                            actionText = "Jelajahi Produk",
                            onActionClick = onNavigateToHome
                        )
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(span = { GridItemSpan(2) }) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Text(
                                    text = "Favorit",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Produk yang kamu simpan",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        items(
                            items = uiState.wishlistItems,
                            key = { "wishlist_${it.product.id}" }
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
}
