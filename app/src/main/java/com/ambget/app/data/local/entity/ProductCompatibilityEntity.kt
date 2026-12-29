package com.ambget.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "product_compatibilities",
    primaryKeys = ["productId", "compatibilityId"],
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CompatibilityEntity::class,
            parentColumns = ["id"],
            childColumns = ["compatibilityId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["productId"]),
        Index(value = ["compatibilityId"])
    ]
)
data class ProductCompatibilityEntity(
    val productId: Long,
    val compatibilityId: Long
)
