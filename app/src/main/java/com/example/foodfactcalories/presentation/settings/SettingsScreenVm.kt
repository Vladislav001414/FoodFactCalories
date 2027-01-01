package com.example.foodfactcalories.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.domain.model.SettingsType
import com.example.foodfactcalories.domain.repository.SettingsDataStoreRepository
import com.example.foodfactcalories.presentation.water_statistic.WaterStatisticScreenUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class SettingsScreenVm @Inject constructor(

    private val settingsRepository: SettingsDataStoreRepository
): ViewModel() {


    val uiState : StateFlow<SettingsScreenUiState> = settingsRepository.getSettings()
        .map { settings ->

            SettingsScreenUiState.Success(settings)
        }
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsScreenUiState.IsLoading
    )

    fun updateSettings(settingsType: SettingsType){
        viewModelScope.launch {
            settingsRepository.saveSettings(settingsType)
        }
    }
}