package com.example.foodfactcalories.presentation.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.domain.repository.FoodDiaryRepository
import com.example.foodfactcalories.domain.repository.NutrientsStatisticRepository
import com.example.foodfactcalories.domain.util.SystemTimeProvider
import com.example.foodfactcalories.presentation.util.UiError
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
class DiaryScreenVM @Inject constructor(
    timeProvider: SystemTimeProvider,
    val foodDiaryRepository: FoodDiaryRepository,
    val nutrientsStatisticRepository: NutrientsStatisticRepository,
): ViewModel() {

    private val _selectedDate = MutableStateFlow(timeProvider.currentDate())
    private val _selectedDayByCalendar = MutableStateFlow(timeProvider.currentDate())
    private val _errorEvents = Channel<UiError>(Channel.BUFFERED)
    val errorEvents = _errorEvents.receiveAsFlow()
    private val _retryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DiaryScreenUiState> = combine(
        _selectedDate,
        _retryTrigger
    ) { date, _ ->
        date
    }.flatMapLatest { date ->
        combine(
            foodDiaryRepository.getFoodToDiary(date),
            nutrientsStatisticRepository.getNutrientsStatistic(date),
            nutrientsStatisticRepository.getMealTypeStatistic(date)
        ) { foodList, nutrientStatistic, mealTypeStatistic ->

            DiaryScreenUiState.Success(
                foodList = foodList,
                nutrientStatistic = nutrientStatistic,
                mealTypeStatistic = mealTypeStatistic,
                calendarDate = _selectedDayByCalendar.value
            ) as DiaryScreenUiState
        }.catch { exception ->
            if (exception is CancellationException) throw exception
            emit(DiaryScreenUiState.Error(UiError.UNKNOWN))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiaryScreenUiState.IsLoading
    )

    fun retry() {
        _retryTrigger.update { it + 1 }
    }


    fun onDeleteFood(id: Int) {

        viewModelScope.launch {
            try {
                foodDiaryRepository.deleteFood(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorEvents.send(e.toUiError())
            }
        }
    }

    fun onCalendarDateSelected(newDate: LocalDate){
        _selectedDayByCalendar.value = newDate
        _selectedDate.value = newDate
    }

    fun onDateSelected(newDate: LocalDate) {
        _selectedDate.value = newDate
    }

}