package com.example.aplikasipos.data.repository

import com.example.aplikasipos.data.model.BackupPayload
import com.example.aplikasipos.data.model.Category
import com.example.aplikasipos.data.model.Customer
import com.example.aplikasipos.data.model.DailySales
import com.example.aplikasipos.data.model.Product
import com.example.aplikasipos.data.model.StoreProfile
import com.example.aplikasipos.data.model.Transaction
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.tasks.await

class BackupRestoreRepository {
    private val firestore = FirebaseFirestore.getInstance()

    private val gson: Gson = GsonBuilder()
        .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ")
        .create()

    suspend fun exportToJson(): Result<String> {
        return try {
            val products = getCollection("products") { doc ->
                requireNotNull(doc.toObject(Product::class.java)) {
                    "Dokumen products/${doc.id} tidak bisa diparse"
                }.copy(id = doc.id)
            }

            val categories = getCollection("categories") { doc ->
                requireNotNull(doc.toObject(Category::class.java)) {
                    "Dokumen categories/${doc.id} tidak bisa diparse"
                }.copy(id = doc.id)
            }

            val customers = getCollection("customers") { doc ->
                requireNotNull(doc.toObject(Customer::class.java)) {
                    "Dokumen customers/${doc.id} tidak bisa diparse"
                }.copy(id = doc.id)
            }

            val transactions = getCollection("transactions") { doc ->
                requireNotNull(doc.toObject(Transaction::class.java)) {
                    "Dokumen transactions/${doc.id} tidak bisa diparse"
                }.copy(id = doc.id)
            }

            val dailySales = getCollection("daily_sales") { doc ->
                requireNotNull(doc.toObject(DailySales::class.java)) {
                    "Dokumen daily_sales/${doc.id} tidak bisa diparse"
                }.copy(id = doc.id)
            }

            val storeProfiles = getCollection("store_profiles") { doc ->
                requireNotNull(doc.toObject(StoreProfile::class.java)) {
                    "Dokumen store_profiles/${doc.id} tidak bisa diparse"
                }.copy(id = doc.id)
            }

            val payload = BackupPayload(
                products = products,
                categories = categories,
                customers = customers,
                transactions = transactions,
                dailySales = dailySales,
                storeProfiles = storeProfiles
            )

            Result.success(gson.toJson(payload))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreFromJson(json: String): Result<Unit> {
        return try {
            val payload = gson.fromJson(json, BackupPayload::class.java)

            validateIds(payload.products.map { it.id }, "products")
            validateIds(payload.categories.map { it.id }, "categories")
            validateIds(payload.customers.map { it.id }, "customers")
            validateIds(payload.transactions.map { it.id }, "transactions")
            validateIds(payload.dailySales.map { it.id }, "daily_sales")
            validateIds(payload.storeProfiles.map { it.id }, "store_profiles")

            writeCollection("products", payload.products, { it.id })
            writeCollection("categories", payload.categories, { it.id })
            writeCollection("customers", payload.customers, { it.id })
            writeCollection("transactions", payload.transactions, { it.id })
            writeCollection("daily_sales", payload.dailySales, { it.id })
            writeCollection("store_profiles", payload.storeProfiles, { it.id })

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun validateIds(ids: List<String>, collection: String) {
        if (ids.any { it.isBlank() }) {
            throw IllegalArgumentException("Backup tidak valid: ada id kosong di koleksi $collection")
        }
    }

    private suspend fun <T : Any> getCollection(
        name: String,
        mapper: (com.google.firebase.firestore.DocumentSnapshot) -> T
    ): List<T> {
        val snapshot = firestore.collection(name).get().await()
        return snapshot.documents.map(mapper)
    }

    private suspend fun <T : Any> writeCollection(
        name: String,
        items: List<T>,
        idSelector: (T) -> String
    ) {
        if (items.isEmpty()) return

        val collection = firestore.collection(name)
        val chunks = items.chunked(450) // safe margin under 500 writes/commit
        for (chunk in chunks) {
            val batch = firestore.batch()
            for (item in chunk) {
                val id = idSelector(item)
                batch.set(collection.document(id), item)
            }
            batch.commit().await()
        }
    }
}
