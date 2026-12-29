package com.ambget.app.ui.feature

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ambget.app.ui.components.AmbPrimaryButton
import com.ambget.app.ui.components.AmbOutlinedButton
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToLogin: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1500)
        onNavigateToLogin()
    }
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.primary) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "AMB`GET",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "P-01: Splash Screen",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.height(24.dp))
            AmbPrimaryButton(text = "Lanjut ke Login", onClick = onNavigateToLogin)
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onNavigateToRegister: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-02: Login", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Masuk (Simulasi)", onClick = onLoginSuccess, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            AmbOutlinedButton(text = "Belum punya akun? Daftar", onClick = onNavigateToRegister, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onBackToLogin: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-03: Registrasi", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Daftar & Masuk", onClick = onRegisterSuccess, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            AmbOutlinedButton(text = "Sudah punya akun? Login", onClick = onBackToLogin, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun HomeScreen(
    onNavigateToSearch: () -> Unit,
    onNavigateToCategory: () -> Unit,
    onNavigateToCatalog: (String?, String?) -> Unit,
    onNavigateToDetail: (String) -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-04: Beranda", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Cari Produk (P-06)", onClick = onNavigateToSearch, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            AmbOutlinedButton(text = "Buka Kategori (P-05)", onClick = onNavigateToCategory, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            AmbOutlinedButton(text = "Lihat Katalog (P-07)", onClick = { onNavigateToCatalog(null, null) }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            AmbOutlinedButton(text = "Detail Produk 1 (P-09)", onClick = { onNavigateToDetail("1") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun CategoryScreen(onSelectCategory: (String) -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-05: Kategori", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Pilih Kategori: Charger", onClick = { onSelectCategory("charger") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun SearchScreen(onSearch: (String) -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-06: Pencarian", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Cari 'Kabel Fast Charging'", onClick = { onSearch("Kabel Fast Charging") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun CatalogScreen(
    categoryId: String?,
    query: String?,
    onNavigateToFilter: () -> Unit,
    onNavigateToDetail: (String) -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-07: Katalog Produk", style = MaterialTheme.typography.headlineMedium)
            if (categoryId != null) Text(text = "Kategori: $categoryId")
            if (query != null) Text(text = "Pencarian: $query")
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Filter & Urutkan (P-08)", onClick = onNavigateToFilter, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            AmbOutlinedButton(text = "Lihat Detail Produk 101 (P-09)", onClick = { onNavigateToDetail("101") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun FilterBottomSheetScreen(onApplyFilter: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-08: Filter & Urutkan (Bottom Sheet)", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Terapkan Filter", onClick = onApplyFilter, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun ProductDetailScreen(productId: String, onNavigateToCart: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-09: Detail Produk (ID: $productId)", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Tambah ke Keranjang & Buka Keranjang (P-10)", onClick = onNavigateToCart, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun CartScreen(onNavigateToCheckout: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-10: Keranjang Belanja", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Checkout (P-11)", onClick = onNavigateToCheckout, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun CheckoutScreen(onConfirmCheckout: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-11: Checkout", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Konfirmasi Pesanan (P-12)", onClick = onConfirmCheckout, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun OrderConfirmationScreen(onViewOrders: () -> Unit, onBackToHome: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-12: Konfirmasi Pesanan Berhasil", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Lihat Riwayat Pesanan (P-14)", onClick = onViewOrders, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            AmbOutlinedButton(text = "Kembali ke Beranda (P-04)", onClick = onBackToHome, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun WishlistScreen(onNavigateToDetail: (String) -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-13: Produk Favorit", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbOutlinedButton(text = "Detail Produk Favorit (P-09)", onClick = { onNavigateToDetail("55") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun OrderHistoryScreen(onNavigateToDetail: (String) -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-14: Riwayat Pesanan", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Lihat Rincian Pesanan #ORD-999 (P-16)", onClick = { onNavigateToDetail("ORD-999") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun ProfileScreen(onNavigateToOrderHistory: () -> Unit, onLogout: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-15: Profil Pengguna", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            AmbPrimaryButton(text = "Riwayat Pesanan (P-14)", onClick = onNavigateToOrderHistory, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            AmbOutlinedButton(text = "Keluar (Logout)", onClick = onLogout, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun OrderDetailScreen(orderId: String) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "P-16: Rincian Pesanan (ID: $orderId)", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Status: Berhasil / Diproses")
        }
    }
}
