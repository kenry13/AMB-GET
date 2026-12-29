package com.ambget.app.data.local.model

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.ambget.app.data.local.entity.CategoryEntity
import com.ambget.app.data.local.entity.CompatibilityEntity
import com.ambget.app.data.local.entity.ProductCompatibilityEntity
import com.ambget.app.data.local.entity.ProductEntity
import com.ambget.app.data.local.entity.ProductImageEntity
import com.ambget.app.data.local.entity.ProductSpecEntity

data class ProductWithDetails(
    @Embedded
    val product: ProductEntity,

    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: CategoryEntity?,

    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val images: List<ProductImageEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val specs: List<ProductSpecEntity>,

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = ProductCompatibilityEntity::class,
            parentColumn = "productId",
            entityColumn = "compatibilityId"
        )
    )
    val compatibilities: List<CompatibilityEntity>
)
