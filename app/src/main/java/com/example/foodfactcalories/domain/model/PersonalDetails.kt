package com.example.foodfactcalories.domain.model

data class PersonalDetails(
    val height: Int,
    val age: Int,
    val currentWeight: Int,
    val targetWeight: Int,
    val goal: String,
    val activityLevel: String
)
