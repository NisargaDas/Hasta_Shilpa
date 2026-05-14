package com.example.hasta_shilpa.repository

import android.net.Uri
import android.util.Log
import com.example.hasta_shilpa.model.Blueprint
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class BlueprintRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    private val uid get() = auth.currentUser?.uid ?: ""

    fun getBlueprints(): Flow<List<Blueprint>> = callbackFlow {
        if (uid.isEmpty()) {
            trySend(emptyList())
            return@callbackFlow
        }
        val subscription = firestore.collection("Blueprints")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val blueprints = snapshot.toObjects(Blueprint::class.java)
                        .sortedByDescending { it.createdAtTimestamp }
                    trySend(blueprints)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun uploadImage(uri: Uri): String {
        val fileName = "blueprints/${UUID.randomUUID()}.jpg"
        val ref = storage.reference.child(fileName)
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun addBlueprint(blueprint: Blueprint): Result<Unit> {
        return try {
            if (uid.isEmpty()) return Result.failure(Exception("User not logged in"))
            val docRef = firestore.collection("Blueprints").document()
            val blueprintWithId = blueprint.copy(blueprintId = docRef.id, userId = uid)
            docRef.set(blueprintWithId).await()
            Log.d("BlueprintRepository", "Blueprint added successfully: ${docRef.id}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("BlueprintRepository", "Error adding blueprint", e)
            Result.failure(e)
        }
    }
}
