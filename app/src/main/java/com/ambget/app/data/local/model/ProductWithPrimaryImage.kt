package com.ambget.app.data.local.model

import androidx.room.Embedded
import com.ambget.app.data.local.entity.ProductEntity

data class ProductWithPrimaryImage(
    @Embedded
    val product: ProductEntity,
    val assetName: String?
)
