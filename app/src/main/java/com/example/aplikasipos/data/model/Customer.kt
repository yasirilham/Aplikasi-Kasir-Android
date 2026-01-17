package com.example.aplikasipos.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Customer(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val loyaltyPoints: Int = 0,
    val totalPurchases: Double = 0.0,
    val transactionCount: Int = 0,
    val customerGroup: CustomerGroup = CustomerGroup.REGULAR,
    val notes: String = "",
    val isActive: Boolean = true,
    @ServerTimestamp
    val createdAt: Date? = null,
    @ServerTimestamp
    val updatedAt: Date? = null
)

enum class CustomerGroup {
    REGULAR,
    MEMBER,
    VIP,
    WHOLESALE
}

data class Discount(
    val type: DiscountType = DiscountType.NONE,
    val value: Double = 0.0,
    val name: String = ""
)

enum class DiscountType {
    NONE,
    PERCENTAGE,  // Persentase (%)
    NOMINAL      // Nilai nominal (Rp)
}
