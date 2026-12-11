package com.example.foodfactcalories.domain.usecase

import jakarta.inject.Inject
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.Int

class FoodNutrientsUseCase@Inject constructor() {
    operator fun invoke(originalNutrient: Double, originalWeight: Int, weightInGrams: Int): Double {
        val rawValue = (originalNutrient * weightInGrams) / originalWeight
        return BigDecimal.valueOf(rawValue)
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()
    }
}