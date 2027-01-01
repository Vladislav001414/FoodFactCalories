package com.example.foodfactcalories.domain.model

import java.time.LocalDate

data class WaterStatistic(
    val id: Int,
    val date: LocalDate,
    val currentWater: Double,
    val targetWater: Double,
    val intakeCount: Int,
    val glassesIntake: Double,
    val avgIntake: Double,
    val unit: UnitSystem
)
