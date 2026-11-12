package com.example.foodfactcalories.presentation.useCases

import android.util.Log
import com.example.foodfactcalories.domain.model.FoodItem
import jakarta.inject.Inject
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.Int
import kotlin.math.roundToInt
import kotlin.math.roundToLong

class FoodNutrientsUseCase@Inject constructor() {
    operator fun invoke(nutrientPer100g: Double, weightInGrams: Int): Double {
        val rawValue = (nutrientPer100g * weightInGrams) / 100.0
        return BigDecimal.valueOf(rawValue)
            .setScale(2, RoundingMode.HALF_UP)
            .toDouble()
    }
}