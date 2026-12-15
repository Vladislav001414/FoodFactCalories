package com.example.foodfactcalories.presentation.water_statistic

import com.example.foodfactcalories.domain.model.WaterItem
import com.example.foodfactcalories.domain.model.WaterStatistic

sealed interface  WaterStatisticScreenUiState {
    object IsLoading: WaterStatisticScreenUiState
    data class Success(val waterList: List<WaterItem>, val waterStatistic: WaterStatistic): WaterStatisticScreenUiState
    data class Error(val resId: Int): WaterStatisticScreenUiState
}