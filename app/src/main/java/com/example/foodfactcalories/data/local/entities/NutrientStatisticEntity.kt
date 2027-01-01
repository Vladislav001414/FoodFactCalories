package com.example.foodfactcalories.data.local.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.time.LocalDate


@Entity(tableName = "nutrientStatistic")
data class NutrientStatisticEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: LocalDate,
    val targetKcal: Int,
    val targetProtein: Double,
    val targetFat: Double,
    val targetCarbohydrates: Double,
)