package com.example.foodfactcalories.domain.layer

sealed interface ScannerEvent {
    data class NavigateToDetails(val barcode: String) : ScannerEvent
    data class ShowNotFoundMessage(val message: String) : ScannerEvent
}