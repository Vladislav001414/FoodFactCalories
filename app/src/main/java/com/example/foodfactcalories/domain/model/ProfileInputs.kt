package com.example.foodfactcalories.domain.model

data class ProfileInputs(
    val height: String = "",
    val heightInches: String = "",
    val heightFt: String = "",
    val age: String = "",
    val currentWeight: String = "",
    val targetWeight: String = "",
    val targetKcal: String = "",
    val targetProtein: String = "",
    val targetFat: String = "",
    val targetCarbs: String = "",
    val targetWater: String = ""
)
