package com.example.expirationtracker.database

import androidx.room.TypeConverter
import com.example.expirationtracker.models.ProductCategory

class Converters {
    @TypeConverter
    fun fromCategory(category: ProductCategory): String {
        return category.name
    }

    @TypeConverter
    fun toCategory(value: String): ProductCategory {
        return ProductCategory.valueOf(value)
    }
}