package com.example.hasta_shilpa.repository

import com.hastashilpa.app.model.Design
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class HomeRepository {
    fun getFeaturedDesigns(): Flow<List<Design>> = flow {
        // Dummy data
        emit(listOf(
            Design("Traditional Pottery", "Elegant handmade pottery", "https://images.unsplash.com/photo-1581009146145-b5ef03a7403f?q=80&w=500", "Pottery"),
            Design("Handwoven Silk", "Traditional silk weaving", "https://images.unsplash.com/photo-1610116306796-6fea9f4fae38?q=80&w=500", "Textile"),
            Design("Wooden Carving", "Detailed wood craftsmanship", "https://images.unsplash.com/photo-1590059530490-674395e8717d?q=80&w=500", "Woodwork")
        ))
    }
}
