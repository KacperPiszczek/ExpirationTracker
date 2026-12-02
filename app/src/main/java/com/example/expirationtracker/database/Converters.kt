package com.example.expirationtracker.database

import androidx.room.TypeConverter
import com.example.expirationtracker.models.ProductCategory
import com.example.expirationtracker.models.ProductState

class Converters {
    @TypeConverter
    fun fromCategory(category: ProductCategory): String {
        return category.name
    }

    @TypeConverter
    fun toCategory(value: String): ProductCategory {
        return ProductCategory.valueOf(value)
    }

    @TypeConverter
    fun fromState(state: ProductState): String {
        return state.name
    }

    @TypeConverter
    fun toState(value: String): ProductState {
        return ProductState.valueOf(value)
    }
}