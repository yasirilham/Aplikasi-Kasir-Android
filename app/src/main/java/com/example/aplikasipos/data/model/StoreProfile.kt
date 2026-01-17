package com.example.aplikasipos.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class StoreProfile(
    @DocumentId
    val id: String = "",
    val storeName: String = "",
    val ownerName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val note: String = "",
    @ServerTimestamp
    val updatedAt: Date? = null
)
