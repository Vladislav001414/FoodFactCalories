package com.example.foodfactcalories.presentation.water_statistic

import com.example.foodfactcalories.domain.model.WaterItem
import com.example.foodfactcalories.domain.model.WaterStatistic
import com.example.foodfactcalories.presentation.util.UiError
import java.time.LocalDate

sealed interface  WaterStatisticScreenUiState {
    object IsLoading: WaterStatisticScreenUiState
    data class Success(val waterList: List<WaterItem>, val waterStatistic: WaterStatistic, val calendarDate: LocalDate): WaterStatisticScreenUiState
    data class Error(val error: UiError): WaterStatisticScreenUiState
}