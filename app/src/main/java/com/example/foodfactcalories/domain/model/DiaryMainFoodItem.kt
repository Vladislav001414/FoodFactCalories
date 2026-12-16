package com.example.foodfactcalories.domain.model

data class DiaryMainFoodItem(
    val id: Int,
    val title: String,
    val image: String,
    val calories: Int,
    val mealType: MealType
)
