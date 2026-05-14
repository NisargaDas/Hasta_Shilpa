package com.example.hasta_shilpa.repository

import android.util.Log
import com.example.hasta_shilpa.model.Material
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class MaterialRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val uid get() = auth.currentUser?.uid ?: ""

    fun getMaterials(): Flow<List<Material>> = callbackFlow {
        if (uid.isEmpty()) {
            trySend(emptyList())
            return@callbackFlow
        }
        val subscription = firestore.collection("materials")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("MaterialRepository", "Error fetching materials", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val materials = snapshot.toObjects(Material::class.java)
                        .sortedByDescending { it.createdAtTimestamp }
                    trySend(materials)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun addMaterial(material: Material): Result<Unit> {
        return try {
            if (uid.isEmpty()) return Result.failure(Exception("User not logged in"))
            val docRef = firestore.collection("materials").document()
            val materialWithId = material.copy(materialId = docRef.id, userId = uid)
            docRef.set(materialWithId).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("MaterialRepository", "Error adding material", e)
            Result.failure(e)
        }
    }

    suspend fun updateMaterial(material: Material): Result<Unit> {
        return try {
            if (material.materialId.isEmpty()) return Result.failure(Exception("Material ID is empty"))
            firestore.collection("materials").document(material.materialId).set(material).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("MaterialRepository", "Error updating material", e)
            Result.failure(e)
        }
    }

    suspend fun deleteMaterial(materialId: String): Result<Unit> {
        return try {
            firestore.collection("materials").document(materialId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
