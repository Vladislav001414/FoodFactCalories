package com.example.foodfactcalories.presentation.water_statistic

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.domain.repository.WaterRepository
import com.example.foodfactcalories.domain.repository.WaterStatisticRepository
import com.example.foodfactcalories.domain.util.TimeProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WaterStatisticScreenVM @Inject constructor(
    private val timeProvider: TimeProvider,
    private val waterRepository: WaterRepository,
    private val waterStatisticRepository: WaterStatisticRepository
): ViewModel() {

    private val _selectedDate = MutableStateFlow(timeProvider.currentDate())



    val uiState: StateFlow<WaterStatisticScreenUiState> = _selectedDate
        .flatMapLatest { date ->
            combine(
                waterRepository.observeWaterItem(date),
                waterStatisticRepository.observeStatisticDay(date)
            ) { waterList, statistic ->
                WaterStatisticScreenUiState.Success(
                    waterList = waterList,
                    waterStatistic = statistic
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WaterStatisticScreenUiState.IsLoading
        )

    fun onAddWater(volume: Int){
        val date = _selectedDate.value
        viewModelScope.launch {
            waterRepository.addNewWaterVolume(volume = volume, date = date)
        }
    }

    fun deleteWater(id: Int){
        viewModelScope.launch {
            waterRepository.deleteWater(id)
        }
    }

    fun onDateSelected(newDate: LocalDate) {
        _selectedDate.value = newDate
        Log.d("DiaryScreenVm", "NEW DATE: ${_selectedDate.value}")
    }
}