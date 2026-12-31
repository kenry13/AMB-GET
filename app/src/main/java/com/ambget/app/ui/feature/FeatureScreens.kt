package com.ambget.app.ui.feature

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ambget.app.ui.components.AmbPrimaryButton
import com.ambget.app.ui.components.AmbOutlinedButton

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
