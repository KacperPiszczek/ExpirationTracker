package com.example.expirationtracker.data

import com.example.expirationtracker.database.AppDatabase

class SampleDataInitializer(
    private val database: AppDatabase
) {
    suspend fun initialize() {
        val dao = database.productDao()

        if (dao.getProductCount() == 0) {
            val sampleProducts = SampleData().getSampleProducts()
            dao.insertAll(sampleProducts)
        }
    }
}