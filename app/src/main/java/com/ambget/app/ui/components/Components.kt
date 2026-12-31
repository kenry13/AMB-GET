package com.ambget.app.ui.components

import com.ambget.app.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ambget.app.ui.theme.AmbGetTheme
import com.ambget.app.ui.theme.TextSecondary
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp ${formatter.format(amount)}"
}

fun getProductImageRes(assetName: String?): Int {
    return when (assetName) {
        "produk_casing" -> R.drawable.produk_casing
        "produk_charger" -> R.drawable.produk_charger
        "produk_earphone" -> R.drawable.produk_earphone
        "produk_holder" -> R.drawable.produk_holder
        "produk_kabel_data" -> R.drawable.produk_kabel_data
        "produk_power_bank" -> R.drawable.produk_power_bank
        "produk_tempered_glass" -> R.drawable.produk_tempered_glass
        else -> R.drawable.ic_launcher_foreground
    }
}

fun getCategoryIconRes(iconName: String?): Int {
    return when (iconName) {
        "ic_charger" -> R.drawable.ic_charger
        "ic_kabel" -> R.drawable.ic_kabel
        "ic_earphone" -> R.drawable.ic_earphone
        "ic_tempered_glass" -> R.drawable.ic_tempered_glass
        "ic_casing" -> R.drawable.ic_casing
        "ic_powerbank" -> R.drawable.ic_powerbank
        "ic_holder" -> R.drawable.ic_holder
        else -> R.drawable.ic_launcher_foreground
    }
}

@Composable
fun AmbPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary
        )
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun AmbOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun ProductCard(
    name: String,
    price: Long,
    imageRes: Int,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatRupiah(price),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = onFavoriteClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorit",
                            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
    title: String = "Tidak ada data",
    onActionClick: (() -> Unit)? = null,
    actionText: String = "Muat Ulang"
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = TextSecondary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        if (onActionClick != null) {
            Spacer(modifier = Modifier.height(24.dp))
            AmbPrimaryButton(text = actionText, onClick = onActionClick)
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Terjadi Kesalahan"
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        AmbPrimaryButton(text = "Coba Lagi", onClick = onRetry)
    }
}

// Previews
@Preview(showBackground = true)
@Composable
fun AmbPrimaryButtonPreview() {
    AmbGetTheme {
        AmbPrimaryButton(text = "Masuk", onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
fun AmbOutlinedButtonPreview() {
    AmbGetTheme {
        AmbOutlinedButton(text = "Daftar", onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
fun ProductCardPreview() {
    AmbGetTheme {
        ProductCard(
            name = "Kabel Data USB-C Fast Charging 100W",
            price = 45000L,
            imageRes = R.drawable.ic_launcher_foreground,
            isFavorite = true,
            onClick = {},
            onFavoriteClick = {},
            modifier = Modifier.width(160.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyStatePreview() {
    AmbGetTheme {
        EmptyState(
            message = "Keranjang belanja Anda masih kosong. Silakan tambahkan produk.",
            onActionClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ErrorStatePreview() {
    AmbGetTheme {
        ErrorState(
            message = "Gagal memuat data dari server. Periksa koneksi internet Anda.",
            onRetry = {}
        )
    }
}
