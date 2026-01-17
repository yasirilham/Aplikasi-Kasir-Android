package com.example.aplikasipos.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Transaction(
    @DocumentId
    val id: String = "",
    val transactionNumber: String = "",
    val items: List<TransactionItem> = emptyList(),
    val subtotal: Double = 0.0,
    val tax: Double = 0.0,
    val discount: Double = 0.0,
    val discountType: String = "NONE", // NONE, PERCENTAGE, NOMINAL
    val total: Double = 0.0,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val amountPaid: Double = 0.0,
    val change: Double = 0.0,
    val cashierId: String = "",
    val cashierName: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val notes: String = "",
    val status: TransactionStatus = TransactionStatus.COMPLETED,
    @ServerTimestamp
    val createdAt: Date? = null
) {
    val totalItems: Int
        get() = items.sumOf { it.quantity }
        
    val profit: Double
        get() = items.sumOf { it.profit }
}

data class TransactionItem(
    val productId: String = "",
    val productName: String = "",
    val quantity: Int = 0,
    val price: Double = 0.0,
    val cost: Double = 0.0,
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val total: Double = 0.0
) {
    val profit: Double
        get() = (price - cost) * quantity
}

enum class PaymentMethod {
    CASH,
    DEBIT_CARD,
    CREDIT_CARD,
    E_WALLET,
    QRIS,
    BANK_TRANSFER
}

enum class TransactionStatus {
    PENDING,
    COMPLETED,
    CANCELLED,
    REFUNDED
}

