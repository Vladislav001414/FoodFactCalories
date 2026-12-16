package com.example.foodfactcalories.domain.model

data class ScannedFood(
    val foodName: String,
    val weight: Int,
    val kcal: Double,
    val protein: Double,
    val fat: Double,
    val carbohydrates: Double,
    val imageUrl: String?,
    val barcode: String
)