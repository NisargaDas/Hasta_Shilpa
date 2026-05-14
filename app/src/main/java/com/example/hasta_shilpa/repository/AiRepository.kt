package com.example.hasta_shilpa.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.vertexai.vertexAI
import com.google.firebase.vertexai.type.content
import com.google.firebase.vertexai.type.generationConfig

class AiRepository {
    // Switched to gemini-2.0-flash as 1.5 models are reporting as retired in some regions
    private val model = Firebase.vertexAI.generativeModel(
        modelName = "gemini-2.0-flash",
        generationConfig = generationConfig {
            temperature = 0.8f
            topK = 40
            topP = 0.95f
        },
        systemInstruction = content {
            text("You are 'Sutra', the master artisan AI for Hasta Shilpa. " +
                 "You are an expert in traditional Indian handicrafts and modern luxury design. " +
                 "Help artisans create professional descriptions and designs.")
        }
    )

    suspend fun generateDesign(prompt: String): String {
        return try {
            val response = model.generateContent("Design idea for: $prompt. Return as plain text.")
            response.text ?: "No suggestion available."
        } catch (e: Exception) {
            Log.e("AiRepository", "Design Error: ${e.message}")
            "ERROR_MSG:${e.localizedMessage}"
        }
    }

    suspend fun generateDescription(productName: String): String {
        return try {
            val response = model.generateContent("Create a compelling marketplace description for: $productName. Keep it concise.")
            response.text ?: "Handcrafted with precision and care."
        } catch (e: Exception) {
            Log.e("AiRepository", "Description Error: ${e.message}")
            "Handcrafted with precision and care."
        }
    }

    suspend fun suggestBlueprintData(productName: String): String {
        return try {
            val response = model.generateContent(
                content {
                    text("Provide a blueprint for '$productName' in JSON format: " +
                         "{ \"height\": 0.0, \"width\": 0.0, \"depth\": 0.0, \"materialQuantity\": \"string\", \"workHours\": 0.0, \"notes\": \"string\" }. " +
                         "Only return the raw JSON object, no markdown.")
                }
            )
            response.text ?: ""
        } catch (e: Exception) {
            Log.e("AiRepository", "Blueprint Error: ${e.message}")
            ""
        }
    }
}
