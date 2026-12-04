package com.example.expirationtracker.data

import com.example.expirationtracker.database.Product
import com.example.expirationtracker.models.ProductCategory
import java.time.LocalDate
import java.time.ZoneId

class SampleData {
    fun getSampleProducts(): List<Product> {
        return listOf(
            Product.create("Frozen pizza", LocalDate.of(2027, 12, 4)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.FOOD),
            Product.create("Lip stick", LocalDate.of(2027, 12, 8)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.COSMETICS),
            Product.create("Strepsils", LocalDate.of(2027, 12, 12)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.MEDICINE)
        )
    }
}