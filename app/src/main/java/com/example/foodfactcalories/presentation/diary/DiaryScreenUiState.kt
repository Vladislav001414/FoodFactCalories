package com.example.foodfactcalories.presentation.diary

import com.example.foodfactcalories.domain.model.DiaryMainFoodItem
import com.example.foodfactcalories.domain.model.MealTypeStatistic
import com.example.foodfactcalories.domain.model.NutrientStatistic
import com.example.foodfactcalories.presentation.util.UiError
import java.time.LocalDate

sealed interface DiaryScreenUiState {
    object IsLoading: DiaryScreenUiState
    data class Success(val foodList: List<DiaryMainFoodItem>, val nutrientStatistic: NutrientStatistic, val mealTypeStatistic: MealTypeStatistic, val calendarDate: LocalDate): DiaryScreenUiState
    data class Error(val error: UiError): DiaryScreenUiState
}