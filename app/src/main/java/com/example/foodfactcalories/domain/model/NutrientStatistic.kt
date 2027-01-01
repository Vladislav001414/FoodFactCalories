package com.example.foodfactcalories.domain.model

import java.time.LocalDate

data class NutrientStatistic(
    val id: Int,
    val date: LocalDate,
    val currentKcal: Int,
    val currentProtein: Double,
    val currentFat: Double,
    val currentCarbohydrates: Double,
    val targetKcal: Int,
    val targetProtein: Double,
    val targetFat: Double,
    val targetCarbohydrates: Double,
    val unit: UnitSystem
)
