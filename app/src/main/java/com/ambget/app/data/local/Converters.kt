package com.ambget.app.data.local

import androidx.room.TypeConverter
import com.ambget.app.data.local.enums.CompatibilityType
import com.ambget.app.data.local.enums.OrderStatus

class Converters {
    @TypeConverter
    fun fromOrderStatus(value: OrderStatus): String = value.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus = OrderStatus.valueOf(value)

    @TypeConverter
    fun fromCompatibilityType(value: CompatibilityType): String = value.name

    @TypeConverter
    fun toCompatibilityType(value: String): CompatibilityType = CompatibilityType.valueOf(value)
}
