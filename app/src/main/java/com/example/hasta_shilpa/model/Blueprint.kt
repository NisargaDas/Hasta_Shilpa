package com.example.hasta_shilpa.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

data class Blueprint(
    @DocumentId val blueprintId: String = "",
    val userId: String = "",
    val productName: String = "",
    val height: Double = 0.0,
    val width: Double = 0.0,
    val depth: Double = 0.0,
    val materialQuantity: String = "",
    val workHours: Double = 0.0,
    val notes: String = "",
    val imageUrl: String? = null,
    val createdAt: Any? = Timestamp.now()
) {
    @get:Exclude
    val createdAtTimestamp: Timestamp get() = createdAt.toTimestamp()
}
