package com.hastashilpa.app.util

object PriceCalculator {
    /**
     * price = materialCost + (materialCost * 0.3) + laborCost
     */
    fun calculatePrice(materialCost: Double, laborCost: Double): Double {
        val profitMargin = materialCost * 0.3
        return materialCost + profitMargin + laborCost
    }
}
