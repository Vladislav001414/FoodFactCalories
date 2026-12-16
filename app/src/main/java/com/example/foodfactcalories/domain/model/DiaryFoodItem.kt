package com.example.foodfactcalories.domain.model

data class DiaryFoodItem(
    val id: Int,
    val title: String,
    val image: String?,
    val weight: Int,
    val mealType: MealType,
    val calories: Int,
    val protein: Int,
    val fat: Int,
    val carbs: Int,
)
