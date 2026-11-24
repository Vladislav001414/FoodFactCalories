package com.example.foodfactcalories.presentation.diary

import com.example.foodfactcalories.domain.model.DiaryFoodItem

sealed interface DiaryScannerUiState {
    object IsLoading: DiaryScannerUiState
    data class Success(val foodsList: List<DiaryFoodItem>): DiaryScannerUiState
    data class Error(val resId: Int): DiaryScannerUiState
}