package com.example.foodfactcalories.presentation.water_statistic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.domain.repository.WaterRepository
import com.example.foodfactcalories.domain.repository.WaterStatisticRepository
import com.example.foodfactcalories.domain.util.TimeProvider
import com.example.foodfactcalories.presentation.util.UiError
import com.example.foodfactcalories.presentation.util.flOzToMl
import com.example.foodfactcalories.presentation.util.toUiError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WaterStatisticScreenVM @Inject constructor(
    timeProvider: TimeProvider,
    private val waterRepository: WaterRepository,
    private val waterStatisticRepository: WaterStatisticRepository
): ViewModel() {

    private val _selectedDate = MutableStateFlow(timeProvider.currentDate())
    private val _selectedDayByCalendar = MutableStateFlow(timeProvider.currentDate())

    private val _errorEvents = Channel<UiError>(Channel.BUFFERED)
    val errorEvents = _errorEvents.receiveAsFlow()
    private val _retryTrigger = MutableStateFlow(0)



    val uiState: StateFlow<WaterStatisticScreenUiState> = combine(_selectedDate, _retryTrigger) { date, _ ->
        date
    }.flatMapLatest { date ->
            combine(
                waterRepository.observeWaterItem(date),
                waterStatisticRepository.observeStatisticDay(date)
            ) { waterList, statistic ->
                WaterStatisticScreenUiState.Success(
                    waterList = waterList,
                    waterStatistic = statistic,
                    calendarDate = _selectedDayByCalendar.value
                ) as WaterStatisticScreenUiState
            }
                .catch { exception ->
                    if (exception is CancellationException) throw exception
                    emit(WaterStatisticScreenUiState.Error(UiError.UNKNOWN))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WaterStatisticScreenUiState.IsLoading
        )

    fun onAddWater(volume: Double){
        val date = _selectedDate.value
        viewModelScope.launch {
            try {
                waterRepository.addNewWaterVolume(volume = volume, date = date)
            } catch (e: CancellationException) {
                throw e
            }
            catch (e: Exception) {
                _errorEvents.send(e.toUiError())
            }
        }
    }

    fun deleteWater(id: Int){
        viewModelScope.launch {
            try {
                waterRepository.deleteWater(id)
            }
            catch (e: CancellationException) {
                throw e
            }
            catch (e: Exception) {
                _errorEvents.send(e.toUiError())
            }
        }
    }

    fun updateWater(id: Int, volume: Double){
        viewModelScope.launch {
            try {
                val unit = (uiState.value as? WaterStatisticScreenUiState.Success ?: return@launch).waterStatistic.unit

                val currentVolume = flOzToMl(volume, unit = unit)
                waterRepository.updateWater(id = id, volume = currentVolume)
            }
            catch (e: CancellationException) {
                throw e
            }
            catch (e: Exception) {
                _errorEvents.send(e.toUiError())
            }
        }
    }

    fun retry() {
        _retryTrigger.update { it + 1 }
    }

    fun onDateSelected(newDate: LocalDate) {
        _selectedDate.value = newDate
    }

    fun onCalendarDateSelected(newDate: LocalDate){
        _selectedDayByCalendar.value = newDate
        _selectedDate.value = newDate
    }

}