package com.example.foodfactcalories.presentation.barcode_scanner

data class BarcodeScannerUiState(
    val isLoading: Boolean = false,
    val isTorchOn: Boolean = false
)