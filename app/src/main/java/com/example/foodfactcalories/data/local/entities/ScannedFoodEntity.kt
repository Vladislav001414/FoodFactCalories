package com.example.foodfactcalories.data.local.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.foodfactcalories.domain.model.MealType
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "scannedFoodList")
data class ScannedFoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val foodName: String,
    val weight: Int,
    val kcal: Double,
    val protein: Double,
    val fat: Double,
    val carbohydrates: Double,
    val imageUrl: String?,
    val barcode: String
)