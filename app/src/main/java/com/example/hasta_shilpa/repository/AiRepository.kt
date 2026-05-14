package com.example.hasta_shilpa.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.vertexai.vertexAI
import com.google.firebase.vertexai.type.content

class AiRepository {
    // Updated to a newer stable version to avoid retirement issues.
    // If your region supports it, 'gemini-1.5-flash-002' is a good choice.
    private val model = Firebase.vertexAI.generativeModel("gemini-1.5-flash-002")

    suspend fun generateDesign(prompt: String): String {
        return try {
            val response = model.generateContent(
                content {
                    text("As a creative assistant for bamboo and cane artisans, provide a detailed and inspiring design idea for: $prompt")
                }
            )
            response.text ?: "No response from AI"
        } catch (e: Exception) {
            Log.e("AiRepository", "Error generating design: ${e.message}", e)
            "AI Suggestion: Modern bamboo product with eco-friendly finish and elegant curves. (Service temporarily unavailable)"
        }
    }

    suspend fun generateDescription(productName: String): String {
        return try {
            val response = model.generateContent(
                content {
                    text("Generate a beautiful, marketing-ready product description for a bamboo/cane product named: $productName")
                }
            )
            response.text ?: "Handcrafted bamboo masterpiece."
        } catch (e: Exception) {
            Log.e("AiRepository", "Error generating description: ${e.message}", e)
            "Beautifully handcrafted bamboo product, made with sustainable materials and traditional techniques."
        }
    }
}
