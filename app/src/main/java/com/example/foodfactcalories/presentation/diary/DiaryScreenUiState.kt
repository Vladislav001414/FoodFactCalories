package com.example.foodfactcalories.presentation.diary

import com.example.foodfactcalories.domain.model.DiaryFoodItem
import com.example.foodfactcalories.domain.model.NutrientStatistic

sealed interface DiaryScreenUiState {
    object IsLoading: DiaryScreenUiState
    data class Success(val foodList: List<DiaryFoodItem>, val nutrientStatistic: NutrientStatistic): DiaryScreenUiState
    data class Error(val resId: Int): DiaryScreenUiState
}