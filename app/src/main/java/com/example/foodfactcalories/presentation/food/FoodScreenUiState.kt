package com.example.foodfactcalories.presentation.food

import androidx.annotation.StringRes
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.model.MainFoodItem
import com.example.foodfactcalories.presentation.util.UiError


enum class FoodTab( @StringRes val tabNameResId: Int) {
    API (R.string.all_food),
    SCANNED(R.string.scanned_products)
}

sealed interface FoodScreenUiState {
    data object IsLoading : FoodScreenUiState

    data class Success(
        val selectedTab: FoodTab = FoodTab.API,
        val searchQuery: String,
        val isSearchingOnline: Boolean = false,
        val apiFood: List<MainFoodItem>,
        val scannedFood: List<MainFoodItem>,
    ) : FoodScreenUiState {
        val currentList: List<MainFoodItem>
            get() = when (selectedTab) {
                FoodTab.API -> apiFood
                FoodTab.SCANNED -> scannedFood
            }
    }

    data class Error(val error: UiError) : FoodScreenUiState
}

