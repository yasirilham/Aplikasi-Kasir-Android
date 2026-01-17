package com.example.aplikasipos.data.model

import java.util.Date

data class BackupPayload(
    val version: Int = 1,
    val createdAt: Date = Date(),
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val customers: List<Customer> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val dailySales: List<DailySales> = emptyList(),
    val storeProfiles: List<StoreProfile> = emptyList()
)
