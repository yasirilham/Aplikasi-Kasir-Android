package com.example.aplikasipos.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class DataDeletionRepository {
    private val firestore = FirebaseFirestore.getInstance()

    private suspend fun deleteCollectionInBatches(collectionPath: String, batchSize: Int = 400) {
        require(batchSize in 1..500) { "batchSize must be between 1 and 500" }

        val collection = firestore.collection(collectionPath)

        while (true) {
            val snapshot = collection
                .orderBy("__name__", Query.Direction.ASCENDING)
                .limit(batchSize.toLong())
                .get()
                .await()

            if (snapshot.isEmpty) return

            val batch = firestore.batch()
            snapshot.documents.forEach { doc ->
                batch.delete(doc.reference)
            }
            batch.commit().await()
        }
    }

    /**
     * Deletes sales + product data from Firestore.
     * Keeps user/store profile/auth data intact.
     */
    suspend fun deleteSalesAndProductsData(): Result<Unit> {
        return try {
            // Product-related
            deleteCollectionInBatches("products")
            deleteCollectionInBatches("categories")

            // Sales-related
            deleteCollectionInBatches("transactions")
            deleteCollectionInBatches("daily_sales")

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
