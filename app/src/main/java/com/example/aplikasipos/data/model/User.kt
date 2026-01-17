package com.example.aplikasipos.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class User(
    @DocumentId
    val id: String = "",
    val email: String = "",
    val name: String = "",
    val role: UserRole = UserRole.CASHIER,
    val phoneNumber: String = "",
    val photoUrl: String = "",
    val isActive: Boolean = true,
    @ServerTimestamp
    val createdAt: Date? = null,
    @ServerTimestamp
    val updatedAt: Date? = null
)

enum class UserRole {
    ADMIN,
    CASHIER,
    MANAGER
}

