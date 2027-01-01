package com.example.foodfactcalories

import com.example.foodfactcalories.domain.model.Settings

sealed interface MainActivityUiState {
    object IsLoading: MainActivityUiState
    data class Success(val settings: Settings) : MainActivityUiState
}