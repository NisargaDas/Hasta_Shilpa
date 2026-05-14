package com.hastashilpa.app.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.hastashilpa.app.model.Product
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class MarketplaceRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val productsCollection = db.collection("products")

    fun getProducts(): Flow<Result<List<Product>>> = callbackFlow {
        val userId = auth.currentUser?.uid
        if (userId == null) {
            trySend(Result.failure(Exception("User not authenticated")))
            close()
            return@callbackFlow
        }

        val subscription = productsCollection
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                val products = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Product::class.java)?.copy(id = doc.id)
                }.orEmpty()
                trySend(Result.success(products))
            }

        awaitClose { subscription.remove() }
    }

    suspend fun saveProduct(product: Product): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid ?: return Result.failure(Exception("User not authenticated"))
            val now = System.currentTimeMillis()
            
            val productData = hashMapOf(
                "name" to product.name,
                "description" to product.description,
                "price" to product.price,
                "imageUrl" to product.imageUrl,
                "userId" to userId,
                "timestamp" to now,
                "updatedAt" to now
            )

            if (product.id.isBlank()) {
                productData["createdAt"] = now
                productsCollection.add(productData).await()
            } else {
                productsCollection.document(product.id).update(productData as Map<String, Any>).await()
            }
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
}
