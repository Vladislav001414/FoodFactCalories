package com.example.foodfactcalories.domain.model

data class DiaryFoodItem(
    val id: Int,
    val title: String,
    val image: String?,
    val weight: Int,
    val mealType: MealType,
    val calories: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
)
