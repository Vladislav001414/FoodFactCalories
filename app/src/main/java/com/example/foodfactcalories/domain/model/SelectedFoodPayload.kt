package com.example.foodfactcalories.domain.model

sealed interface SelectedFoodPayload {
    data class ApiProduct(
        val foodId: Int,
        val imageUrl: String
    ) : SelectedFoodPayload

    data class ScannedBarcode(
        val barcode: String,
    ) : SelectedFoodPayload

    data class DiaryEditFood(
        val id: Int?,
    ): SelectedFoodPayload
}
