package com.ambget.app.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.ambget.app.data.local.entity.CartItemEntity
import com.ambget.app.data.local.entity.ProductEntity

data class CartItemWithProduct(
    @Embedded
    val cartItem: CartItemEntity,

    @Relation(
        parentColumn = "productId",
        entityColumn = "id"
    )
    val product: ProductEntity
)
