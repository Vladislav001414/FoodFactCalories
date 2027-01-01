package com.example.foodfactcalories.presentation.food_detail

import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.UnitSystem
import com.example.foodfactcalories.presentation.util.UiError

sealed interface FoodDetailsUiState {
    data object Loading : FoodDetailsUiState
    data class Success(val baseFood: FoodItem, val currentFood: FoodItem, val unit: UnitSystem = UnitSystem.METRIC) : FoodDetailsUiState
    data class Error(val error: UiError) : FoodDetailsUiState
}

