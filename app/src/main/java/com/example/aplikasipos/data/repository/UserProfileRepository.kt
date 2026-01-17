package com.example.aplikasipos.data.repository

import com.example.aplikasipos.data.model.User
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserProfileRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private fun uidOrNull(): String? = auth.currentUser?.uid

    fun observeCurrentUser(): Flow<User?> = callbackFlow {
        val uid = uidOrNull()
        if (uid == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = firestore.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot == null || !snapshot.exists()) {
                    trySend(null)
                } else {
                    trySend(snapshot.toObject(User::class.java))
                }
            }

        awaitClose { listener.remove() }
    }

    suspend fun updateUserName(name: String): Result<Unit> {
        return try {
            val uid = uidOrNull() ?: return Result.failure(IllegalStateException("User not logged in"))
            firestore.collection("users").document(uid)
                .update(
                    mapOf(
                        "name" to name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setProfilePhotoUrl(photoUrl: String): Result<Unit> {
        return try {
            val uid = uidOrNull() ?: return Result.failure(IllegalStateException("User not logged in"))
            firestore.collection("users").document(uid)
                .update(
                    mapOf(
                        "photoUrl" to photoUrl,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> {
        return try {
            val user = auth.currentUser ?: return Result.failure(IllegalStateException("User not logged in"))
            val email = user.email ?: return Result.failure(IllegalStateException("Email user tidak ditemukan"))

            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()
            user.updatePassword(newPassword).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
