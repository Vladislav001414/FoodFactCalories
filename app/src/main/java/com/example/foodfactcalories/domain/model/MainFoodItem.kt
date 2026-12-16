package com.example.foodfactcalories.domain.model


sealed interface FoodKey{
    data class ScannedKey(val barcode: String): FoodKey
    data class ApiKey(val id: Int): FoodKey
}
data class MainFoodItem(
    val key: FoodKey,
    val name: String,
    val image: String,
)
