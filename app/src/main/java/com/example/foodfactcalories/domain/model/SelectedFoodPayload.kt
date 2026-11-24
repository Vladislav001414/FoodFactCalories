package com.example.foodfactcalories.domain.model

sealed interface SelectedFoodPayload {
    data class ApiProduct(
        val foodId: Int,
        val imageUrl: String
    ) : SelectedFoodPayload

    data class ScannedBarcode(
        val barcode: String,
        val foodItem: FoodItem
    ) : SelectedFoodPayload
}
