package com.hastashilpa.app.repository

object PriceCalculator {
    fun calculate(materialCost: Double, laborCost: Double): Double {
        return materialCost + (materialCost * 0.3) + laborCost
    }
}
