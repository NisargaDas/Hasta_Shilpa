package com.example.hasta_shilpa.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import java.util.Date

/**
 * Extension function to safely convert any object (Long or Timestamp) to a Firebase Timestamp.
 * This prevents crashes when Firestore documents have mixed types for date fields.
 */
fun Any?.toTimestamp(): Timestamp {
    return when (this) {
        is Timestamp -> this
        is Long -> Timestamp(Date(this))
        is Date -> Timestamp(this)
        else -> Timestamp.now()
    }
}

data class User(
    @DocumentId val userId: String = "",
    val name: String = "",
    val email: String = "",
    val createdAt: Any? = Timestamp.now()
) {
    @get:Exclude
    val createdAtTimestamp: Timestamp get() = createdAt.toTimestamp()
}

data class Product(
    @DocumentId val productId: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val materialCost: Double = 0.0,
    val laborCost: Double = 0.0,
    val createdAt: Any? = Timestamp.now(),
    val updatedAt: Any? = Timestamp.now()
) {
    @get:Exclude
    val createdAtTimestamp: Timestamp get() = createdAt.toTimestamp()
    
    @get:Exclude
    val updatedAtTimestamp: Timestamp get() = updatedAt.toTimestamp()
}

data class Material(
    @DocumentId val materialId: String = "",
    val userId: String = "",
    val name: String = "",
    val cost: Double = 0.0,
    val quantity: Double = 0.0,
    val createdAt: Any? = Timestamp.now()
) {
    @get:Exclude
    val createdAtTimestamp: Timestamp get() = createdAt.toTimestamp()
}

data class Design(
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val category: String = ""
)

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
    object Empty : UiState<Nothing>()
}
