package com.example.foodfactcalories.presentation.useCases

import android.util.Log
import com.example.foodfactcalories.domain.model.FoodItem
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.Int
import kotlin.math.roundToInt
import kotlin.math.roundToLong

class FoodNutrientsUseCase() {

    fun equalsProductWeight(protein: Double, fat: Double, carbs: Double): Int{
        val result = protein + fat + carbs
        Log.d("UseCase", result.toString())
        return result.toInt()
    }

    fun equalsNutrient(percentNutrient: Double, weight: Int) : Double{
        val result = BigDecimal((weight/100F * percentNutrient).toString())
            .setScale(1, RoundingMode.HALF_UP)
            .toDouble()
        return result
    }
}