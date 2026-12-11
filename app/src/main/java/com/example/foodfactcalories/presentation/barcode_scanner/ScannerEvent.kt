package com.example.foodfactcalories.presentation.barcode_scanner

import com.example.foodfactcalories.domain.model.FoodItem

sealed interface ScannerEvent {
    data class NavigateToDetails(val barcode: String, val foodItem: FoodItem) : ScannerEvent
    data class ShowNotFoundMessage(val message: String) : ScannerEvent
}