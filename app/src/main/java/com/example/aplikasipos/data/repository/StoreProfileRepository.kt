package com.example.aplikasipos.data.repository

import com.example.aplikasipos.data.model.StoreProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class StoreProfileRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun getUidOrNull(): String? = auth.currentUser?.uid

    private fun docRef(uid: String) = firestore.collection("store_profiles").document(uid)

    fun observeStoreProfile(): Flow<StoreProfile?> = callbackFlow {
        val uid = getUidOrNull()
        if (uid == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = docRef(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot == null || !snapshot.exists()) {
                    trySend(null)
                    return@addSnapshotListener
                }

                trySend(snapshot.toObject(StoreProfile::class.java))
            }

        awaitClose { listener.remove() }
    }

    suspend fun upsertStoreProfile(profile: StoreProfile): Result<Unit> {
        return try {
            val uid = getUidOrNull() ?: return Result.failure(IllegalStateException("User not logged in"))
            docRef(uid).set(profile.copy(id = uid)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteStoreProfile(): Result<Unit> {
        return try {
            val uid = getUidOrNull() ?: return Result.failure(IllegalStateException("User not logged in"))
            docRef(uid).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
