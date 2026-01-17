package com.example.aplikasipos.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class DailySales(
    @DocumentId
    val id: String = "",
    val date: String = "", // Format: yyyy-MM-dd
    val totalTransactions: Int = 0,
    val totalItems: Int = 0,
    val totalRevenue: Double = 0.0,
    val totalProfit: Double = 0.0,
    val totalCost: Double = 0.0,
    val cashPayments: Double = 0.0,
    val cardPayments: Double = 0.0,
    val ewalletPayments: Double = 0.0,
    val transferPayments: Double = 0.0,
    @ServerTimestamp
    val updatedAt: Date? = null
)

data class SalesReport(
    val startDate: String = "",
    val endDate: String = "",
    val totalRevenue: Double = 0.0,
    val totalProfit: Double = 0.0,
    val totalTransactions: Int = 0,
    val totalItems: Int = 0,
    val averageTransaction: Double = 0.0,
    val topProducts: List<ProductSales> = emptyList(),
    val dailySales: List<DailySales> = emptyList()
)

data class ProductSales(
    val productId: String = "",
    val productName: String = "",
    val quantitySold: Int = 0,
    val revenue: Double = 0.0,
    val profit: Double = 0.0
)

