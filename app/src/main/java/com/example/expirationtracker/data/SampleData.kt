package com.example.expirationtracker.data

import com.example.expirationtracker.database.Product
import com.example.expirationtracker.models.ProductCategory
import java.time.LocalDate
import java.time.ZoneId

class SampleData {
    fun getSampleProducts(): List<Product> {
        return listOf(
            Product.create("Frozen pizza", LocalDate.of(2025, 12, 4)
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
                .toEpochMilli(), ProductCategory.MEDICINE),

            Product.create("Milk", LocalDate.of(2026, 12, 14)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.FOOD),

            Product.create("Yogurt", LocalDate.of(2026, 12, 16)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.FOOD),

            Product.create("Paracetamol", LocalDate.of(2028, 5, 20)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.MEDICINE),

            Product.create("Shampoo", LocalDate.of(2027, 8, 15)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.COSMETICS),

            Product.create("Toothpaste", LocalDate.of(2027, 6, 10)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.COSMETICS),

            Product.create("Orange juice", LocalDate.of(2026, 12, 20)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.FOOD),

            Product.create("Vitamin C", LocalDate.of(2028, 3, 10)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.MEDICINE),

            Product.create("Face cream", LocalDate.of(2027, 11, 5)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.COSMETICS),

            Product.create("Butter", LocalDate.of(2026, 12, 18)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(), ProductCategory.FOOD)
        )
    }
}