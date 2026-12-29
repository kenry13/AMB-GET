package com.ambget.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ambget.app.data.local.enums.CompatibilityType

@Entity(tableName = "compatibilities")
data class CompatibilityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: CompatibilityType
)
