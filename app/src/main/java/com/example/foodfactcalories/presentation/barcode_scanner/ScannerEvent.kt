package com.example.foodfactcalories.presentation.barcode_scanner

import androidx.annotation.StringRes
import com.example.foodfactcalories.domain.model.FoodItem

sealed interface ScannerEvent {
    data class NavigateToDetails(val barcode: String, val foodItem: FoodItem) : ScannerEvent
    class ShowNotFoundMessage(
        @StringRes val messageResId: Int,
        vararg val args: Any
    ) : ScannerEvent
}