package com.example.aplikasipos.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Product(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val cost: Double = 0.0,
    val stock: Int = 0,
    val minStock: Int = 0,
    val barcode: String = "",
    val sku: String = "",
    val imageUrl: String = "",
    val isActive: Boolean = true,
    @ServerTimestamp
    val createdAt: Date? = null,
    @ServerTimestamp
    val updatedAt: Date? = null
) {
    val profit: Double
        get() = price - cost
        
    val profitMargin: Double
        get() = if (price > 0) ((price - cost) / price) * 100 else 0.0
        
    val isLowStock: Boolean
        get() = stock <= minStock
}

data class Category(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val icon: String = "",
    @ServerTimestamp
    val createdAt: Date? = null
)

