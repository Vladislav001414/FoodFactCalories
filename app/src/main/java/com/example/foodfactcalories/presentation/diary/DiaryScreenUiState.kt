package com.example.foodfactcalories.presentation.diary

import com.example.foodfactcalories.domain.model.DiaryFoodItem
import com.example.foodfactcalories.domain.model.DiaryMainFoodItem
import com.example.foodfactcalories.domain.model.MealTypeStatistic
import com.example.foodfactcalories.domain.model.NutrientStatistic

sealed interface DiaryScreenUiState {
    object IsLoading: DiaryScreenUiState
    data class Success(val foodList: List<DiaryMainFoodItem>, val nutrientStatistic: NutrientStatistic, val mealTypeStatistic: MealTypeStatistic): DiaryScreenUiState
    data class Error(val resId: Int): DiaryScreenUiState
}