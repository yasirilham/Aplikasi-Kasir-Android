package com.example.aplikasipos.data.repository

import com.example.aplikasipos.data.model.Transaction
import com.example.aplikasipos.data.model.TransactionItem
import com.example.aplikasipos.data.model.DailySales
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

class TransactionRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val transactionsCollection = firestore.collection("transactions")
    private val dailySalesCollection = firestore.collection("daily_sales")
    private val productRepository = ProductRepository()
    
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    fun getAllTransactions(): Flow<List<Transaction>> = callbackFlow {
        val listener = transactionsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val transactions = snapshot?.toObjects(Transaction::class.java) ?: emptyList()
                trySend(transactions)
            }
        
        awaitClose { listener.remove() }
    }
    
    fun getTodayTransactions(): Flow<List<Transaction>> = callbackFlow {
        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
        
        val listener = transactionsCollection
            .whereGreaterThanOrEqualTo("createdAt", startOfDay)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val transactions = snapshot?.toObjects(Transaction::class.java) ?: emptyList()
                trySend(transactions)
            }
        
        awaitClose { listener.remove() }
    }
    
    suspend fun getTransactionsByDateRange(startDate: Date, endDate: Date): Result<List<Transaction>> {
        return try {
            val snapshot = transactionsCollection
                .whereGreaterThanOrEqualTo("createdAt", startDate)
                .whereLessThanOrEqualTo("createdAt", endDate)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            Result.success(snapshot.toObjects(Transaction::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun addTransaction(transaction: Transaction): Result<String> {
        return try {
            // Generate transaction number
            val transactionNumber = generateTransactionNumber()
            
            // Create transaction document
            val docRef = transactionsCollection.document()
            val newTransaction = transaction.copy(
                id = docRef.id,
                transactionNumber = transactionNumber
            )
            
            // Save transaction
            docRef.set(newTransaction).await()
            
            // Update product stocks
            updateProductStocks(transaction.items)
            
            // Update daily sales
            updateDailySales(newTransaction)
            
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun generateTransactionNumber(): String {
        val date = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val count = transactionsCollection
            .whereGreaterThanOrEqualTo("createdAt", getTodayStart())
            .get()
            .await()
            .size()
        
        return "TRX-$date-${String.format("%04d", count + 1)}"
    }
    
    private fun getTodayStart(): Date {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }
    
    private suspend fun updateProductStocks(items: List<TransactionItem>) {
        items.forEach { item ->
            val productResult = productRepository.getProductById(item.productId)
            productResult.getOrNull()?.let { product ->
                val newStock = product.stock - item.quantity
                productRepository.updateStock(product.id, newStock)
            }
        }
    }
    
    private suspend fun updateDailySales(transaction: Transaction) {
        try {
            val today = dateFormat.format(Date())
            val docRef = dailySalesCollection.document(today)
            
            val snapshot = docRef.get().await()
            
            if (snapshot.exists()) {
                val dailySales = snapshot.toObject(DailySales::class.java)!!
                val updated = dailySales.copy(
                    totalTransactions = dailySales.totalTransactions + 1,
                    totalItems = dailySales.totalItems + transaction.totalItems,
                    totalRevenue = dailySales.totalRevenue + transaction.total,
                    totalProfit = dailySales.totalProfit + transaction.profit,
                    totalCost = dailySales.totalCost + transaction.items.sumOf { it.cost * it.quantity },
                    cashPayments = dailySales.cashPayments + if (transaction.paymentMethod.name.contains("CASH")) transaction.total else 0.0,
                    cardPayments = dailySales.cardPayments + if (transaction.paymentMethod.name.contains("CARD")) transaction.total else 0.0,
                    ewalletPayments = dailySales.ewalletPayments + if (transaction.paymentMethod.name.contains("WALLET") || transaction.paymentMethod.name.contains("QRIS")) transaction.total else 0.0,
                    transferPayments = dailySales.transferPayments + if (transaction.paymentMethod.name.contains("TRANSFER")) transaction.total else 0.0
                )
                docRef.set(updated).await()
            } else {
                val newDailySales = DailySales(
                    id = today,
                    date = today,
                    totalTransactions = 1,
                    totalItems = transaction.totalItems,
                    totalRevenue = transaction.total,
                    totalProfit = transaction.profit,
                    totalCost = transaction.items.sumOf { it.cost * it.quantity },
                    cashPayments = if (transaction.paymentMethod.name.contains("CASH")) transaction.total else 0.0,
                    cardPayments = if (transaction.paymentMethod.name.contains("CARD")) transaction.total else 0.0,
                    ewalletPayments = if (transaction.paymentMethod.name.contains("WALLET") || transaction.paymentMethod.name.contains("QRIS")) transaction.total else 0.0,
                    transferPayments = if (transaction.paymentMethod.name.contains("TRANSFER")) transaction.total else 0.0
                )
                docRef.set(newDailySales).await()
            }
        } catch (e: Exception) {
            // Log error but don't fail the transaction
            e.printStackTrace()
        }
    }
    
    suspend fun getDailySalesByDateRange(startDate: String, endDate: String): Result<List<DailySales>> {
        return try {
            val snapshot = dailySalesCollection
                .whereGreaterThanOrEqualTo("date", startDate)
                .whereLessThanOrEqualTo("date", endDate)
                .orderBy("date", Query.Direction.ASCENDING)
                .get()
                .await()
            
            Result.success(snapshot.toObjects(DailySales::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

