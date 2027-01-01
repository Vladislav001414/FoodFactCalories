package com.example.foodfactcalories.domain.model

data class PersonalDetails(
    val height: Double,
    val age: Int,
    val currentWeight: Double,
    val targetWeight: Double,
    val goal: GoalOption,
    val activityLevel: ActivityOption
)
