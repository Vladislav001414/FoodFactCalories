package com.example.foodfactcalories.presentation.food_detail

import com.example.foodfactcalories.domain.model.FoodItem

sealed interface FoodDetailsUiState {
//    data object Loading : FoodDetailsUiState
    data class Success(
        val baseFood: FoodItem,
        val currentFood: FoodItem
        ) : FoodDetailsUiState
    data class Error(val message: String) : FoodDetailsUiState
}
