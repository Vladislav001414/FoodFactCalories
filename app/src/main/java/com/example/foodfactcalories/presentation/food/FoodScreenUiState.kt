package com.example.foodfactcalories.presentation.food

import com.example.foodfactcalories.domain.model.MainFoodItem


enum class FoodTab(val tabName: String) {
    API ("All food"),
    SCANNED("Scanned")
}

sealed interface FoodScreenUiState {
    data object IsLoading : FoodScreenUiState

    data class Success(
        val selectedTab: FoodTab = FoodTab.API,
        val apiFood: List<MainFoodItem>,
        val scannedFood: List<MainFoodItem>,
    ) : FoodScreenUiState {
        val currentList: List<MainFoodItem>
            get() = when (selectedTab) {
                FoodTab.API -> apiFood
                FoodTab.SCANNED -> scannedFood
            }
    }

    data class Error(val message: String) : FoodScreenUiState
}

