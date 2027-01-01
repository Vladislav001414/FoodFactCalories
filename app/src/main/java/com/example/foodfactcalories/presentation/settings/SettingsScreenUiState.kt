package com.example.foodfactcalories.presentation.settings

import com.example.foodfactcalories.domain.model.Settings

sealed interface SettingsScreenUiState {

    object IsLoading: SettingsScreenUiState

    data class Success(val settings: Settings): SettingsScreenUiState

    data class Error(val eResId: Int): SettingsScreenUiState

}