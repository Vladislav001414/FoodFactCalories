package com.example.foodfactcalories.domain.model

import androidx.compose.ui.text.font.FontWeight

data class FoodItem(
    val title: String,
    val image: String?,
    val weight: Int,
    val calories: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
)
