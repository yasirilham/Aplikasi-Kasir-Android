package com.example.aplikasipos.data.repository

import android.net.Uri
import com.example.aplikasipos.data.model.Product
import com.example.aplikasipos.data.model.Category
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ProductRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val productsCollection = firestore.collection("products")
    private val categoriesCollection = firestore.collection("categories")
    private val productImagesRef = FirebaseStorage.getInstance().reference.child("product_images")

    suspend fun uploadProductImage(imageUri: Uri, productIdHint: String?): Result<String> {
        return try {
            val safeHint = productIdHint?.takeIf { it.isNotBlank() } ?: "new"
            val filename = "${safeHint}_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg"
            val ref = productImagesRef.child(filename)
            val snapshot = ref.putFile(imageUri).await()
            val downloadUrl = snapshot.storage.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Exception) {
            if (e is StorageException) {
                val hint = when (e.errorCode) {
                    StorageException.ERROR_NOT_AUTHORIZED,
                    StorageException.ERROR_NOT_AUTHENTICATED ->
                        "Tidak punya izin akses Firebase Storage. Pastikan user sudah login dan Storage Rules mengizinkan request.auth != null."

                    StorageException.ERROR_OBJECT_NOT_FOUND ->
                        "Object tidak ditemukan. Biasanya karena Firebase Storage belum diaktifkan (Create bucket) atau rules menolak akses baca."

                    StorageException.ERROR_BUCKET_NOT_FOUND ->
                        "Bucket Firebase Storage tidak ditemukan. Pastikan Storage sudah dibuat di Firebase Console (Create bucket)."

                    else -> null
                }

                val extra = "(code=${e.errorCode}, http=${e.httpResultCode})"
                val message = listOfNotNull(e.message, hint, extra).joinToString("\n")
                return Result.failure(IllegalStateException(message, e))
            }
            Result.failure(e)
        }
    }
    
    fun getAllProducts(): Flow<List<Product>> = callbackFlow {
        val listener = productsCollection
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                trySend(products)
            }
        
        awaitClose { listener.remove() }
    }
    
    fun getActiveProducts(): Flow<List<Product>> = callbackFlow {
        val listener = productsCollection
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                trySend(products.sortedBy { it.name })
            }
        
        awaitClose { listener.remove() }
    }
    
    fun getProductsByCategory(category: String): Flow<List<Product>> = callbackFlow {
        val listener = productsCollection
            .whereEqualTo("category", category)
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                trySend(products.sortedBy { it.name })
            }
        
        awaitClose { listener.remove() }
    }
    
    fun getLowStockProducts(): Flow<List<Product>> = callbackFlow {
        val listener = productsCollection
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                trySend(products.filter { it.isLowStock })
            }
        
        awaitClose { listener.remove() }
    }
    
    suspend fun getProductById(productId: String): Result<Product?> {
        return try {
            val document = productsCollection.document(productId).get().await()
            Result.success(document.toObject(Product::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun addProduct(product: Product): Result<String> {
        return try {
            val docRef = productsCollection.document()
            val newProduct = product.copy(id = docRef.id)
            docRef.set(newProduct).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateProduct(product: Product): Result<Unit> {
        return try {
            productsCollection.document(product.id).set(product).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            productsCollection.document(productId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateStock(productId: String, newStock: Int): Result<Unit> {
        return try {
            productsCollection.document(productId)
                .update("stock", newStock)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun searchProducts(query: String): Result<List<Product>> {
        return try {
            val snapshot = productsCollection
                .whereEqualTo("isActive", true)
                .get()
                .await()
            
            val products = snapshot.toObjects(Product::class.java)
            val filtered = products.filter { 
                it.name.contains(query, ignoreCase = true) ||
                it.barcode.contains(query, ignoreCase = true) ||
                it.sku.contains(query, ignoreCase = true)
            }
            Result.success(filtered)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Categories
    fun getAllCategories(): Flow<List<Category>> = callbackFlow {
        val listener = categoriesCollection
            .orderBy("name", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val categories = snapshot?.toObjects(Category::class.java) ?: emptyList()
                trySend(categories)
            }
        
        awaitClose { listener.remove() }
    }
    
    suspend fun addCategory(category: Category): Result<String> {
        return try {
            val docRef = categoriesCollection.document()
            val newCategory = category.copy(id = docRef.id)
            docRef.set(newCategory).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        return try {
            categoriesCollection.document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

