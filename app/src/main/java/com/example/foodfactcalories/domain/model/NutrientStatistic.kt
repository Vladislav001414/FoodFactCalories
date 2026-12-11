package com.example.foodfactcalories.domain.model

import java.time.LocalDate

data class NutrientStatistic(
    val id: Int,
    val date: LocalDate,
    val currentKcal: Int,
    val currentProtein: Int,
    val currentFat: Int,
    val currentCarbohydrates: Int,
    val targetKcal: Int,
    val targetProtein: Int,
    val targetFat: Int,
    val targetCarbohydrates: Int,
)
