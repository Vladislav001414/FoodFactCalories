package com.example.foodfactcalories.presentation.barcode_scanner

sealed interface ScannerEvent {
    data class NavigateToDetails(val barcode: String) : ScannerEvent
    data class ShowNotFoundMessage(val message: String) : ScannerEvent
}