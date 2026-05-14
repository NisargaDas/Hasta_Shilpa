package com.hastashilpa.app.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class User(
    @DocumentId val userId: String = "",
    val name: String = "",
    val email: String = "",
    val createdAt: Timestamp = Timestamp.now()
)

data class Product(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val materialCost: Double = 0.0,
    val laborCost: Double = 0.0,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)

data class Material(
    @DocumentId val materialId: String = "",
    val userId: String = "",
    val name: String = "",
    val cost: Double = 0.0,
    val quantity: Double = 0.0,
    val createdAt: Timestamp = Timestamp.now()
)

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
