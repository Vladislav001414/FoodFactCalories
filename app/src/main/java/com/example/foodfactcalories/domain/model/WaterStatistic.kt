package com.example.foodfactcalories.domain.model

import java.time.LocalDate

data class WaterStatistic(
    val id: Int,
    val date: LocalDate,
    val currentWater: Int,
    val targetWater: Int,
)
