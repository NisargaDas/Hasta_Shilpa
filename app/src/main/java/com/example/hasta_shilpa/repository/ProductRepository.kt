package com.example.hasta_shilpa.repository

import android.net.Uri
import android.util.Log
import com.example.hasta_shilpa.model.Product
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ProductRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    private val uid get() = auth.currentUser?.uid ?: ""

    fun getProducts(): Flow<List<Product>> = callbackFlow {
        if (uid.isEmpty()) {
            trySend(emptyList())
            return@callbackFlow
        }
        val subscription = firestore.collection("products")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val products = snapshot.toObjects(Product::class.java)
                        .sortedByDescending { it.createdAtTimestamp }
                    trySend(products)
                }
            }
        awaitClose { subscription.remove() }
    }

    fun getAllMarketplaceProducts(): Flow<List<Product>> = callbackFlow {
        val subscription = firestore.collection("products")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val products = snapshot.toObjects(Product::class.java)
                        .sortedByDescending { it.createdAtTimestamp }
                    trySend(products)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun uploadImage(uri: Uri): String {
        val fileName = "products/${UUID.randomUUID()}.jpg"
        val ref = storage.reference.child(fileName)
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun addProduct(product: Product): Result<Unit> {
        return try {
            if (uid.isEmpty()) return Result.failure(Exception("User not logged in"))
            val docRef = firestore.collection("products").document()
            val productWithId = product.copy(productId = docRef.id, userId = uid)
            docRef.set(productWithId).await()
            Log.d("ProductRepository", "Product added successfully: ${docRef.id}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("ProductRepository", "Error adding product", e)
            Result.failure(e)
        }
    }

    suspend fun updateProduct(product: Product): Result<Unit> {
        return try {
            if (product.productId.isEmpty()) return Result.failure(Exception("Product ID is empty"))
            firestore.collection("products").document(product.productId).set(product).await()
            Log.d("ProductRepository", "Product updated successfully: ${product.productId}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("ProductRepository", "Error updating product", e)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            firestore.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
