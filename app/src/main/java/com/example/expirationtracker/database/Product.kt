package com.example.expirationtracker.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.expirationtracker.models.ProductCategory
import com.example.expirationtracker.models.ProductState

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val expirationDate: Long,
    val category: ProductCategory,
    val quantity: Float?,
    val unit: String?,
    val state: ProductState,
    val image: ByteArray?
)