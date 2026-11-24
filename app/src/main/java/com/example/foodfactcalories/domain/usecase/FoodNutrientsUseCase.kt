package com.example.foodfactcalories.domain.usecase

import jakarta.inject.Inject
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.Int

class FoodNutrientsUseCase@Inject constructor() {
    operator fun invoke(nutrientPer100g: Double, weightInGrams: Int): Double {
        val rawValue = (nutrientPer100g * weightInGrams) / 100.0
        return BigDecimal.valueOf(rawValue)
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()
    }
}