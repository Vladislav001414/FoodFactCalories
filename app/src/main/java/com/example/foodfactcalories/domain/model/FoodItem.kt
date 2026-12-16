package com.example.foodfactcalories.domain.model

data class FoodItem(
    val title: String,
    val image: String?,
    val weight: Int,
    val calories: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
)
