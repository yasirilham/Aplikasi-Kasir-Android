package com.example.aplikasipos.data.repository

import com.example.aplikasipos.data.model.Customer
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CustomerRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val customersCollection = firestore.collection("customers")
    
    fun getCustomersFlow(): Flow<List<Customer>> = callbackFlow {
        val subscription = customersCollection
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val customers = snapshot?.documents?.mapNotNull { 
                    it.toObject(Customer::class.java)
                } ?: emptyList()
                
                trySend(customers)
            }
        
        awaitClose { subscription.remove() }
    }
    
    fun searchCustomers(query: String): Flow<List<Customer>> = callbackFlow {
        val subscription = customersCollection
            .orderBy("name")
            .startAt(query)
            .endAt(query + "\uf8ff")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val customers = snapshot?.documents?.mapNotNull { 
                    it.toObject(Customer::class.java)
                } ?: emptyList()
                
                trySend(customers)
            }
        
        awaitClose { subscription.remove() }
    }
    
    suspend fun getCustomerById(customerId: String): Result<Customer?> {
        return try {
            val snapshot = customersCollection.document(customerId).get().await()
            Result.success(snapshot.toObject(Customer::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun addCustomer(customer: Customer): Result<String> {
        return try {
            val docRef = customersCollection.add(customer).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateCustomer(customerId: String, customer: Customer): Result<Unit> {
        return try {
            customersCollection.document(customerId).set(customer).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteCustomer(customerId: String): Result<Unit> {
        return try {
            customersCollection.document(customerId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateLoyaltyPoints(customerId: String, points: Int): Result<Unit> {
        return try {
            customersCollection.document(customerId)
                .update("loyaltyPoints", points)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun incrementPurchase(customerId: String, amount: Double): Result<Unit> {
        return try {
            val customerRef = customersCollection.document(customerId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(customerRef)
                val customer = snapshot.toObject(Customer::class.java)
                customer?.let {
                    transaction.update(customerRef, mapOf(
                        "totalPurchases" to it.totalPurchases + amount,
                        "transactionCount" to it.transactionCount + 1
                    ))
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
