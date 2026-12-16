package com.example.foodfactcalories.presentation.diary

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.data.cache.SelectedFoodCache
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.repository.FoodDiaryRepository
import com.example.foodfactcalories.domain.repository.NutrientsStatisticRepository
import com.example.foodfactcalories.domain.util.SystemTimeProvider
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
class DiaryScreenVM @Inject constructor(
    timeProvider: SystemTimeProvider,
    val foodDiaryRepository: FoodDiaryRepository,
    val nutrientsStatisticRepository: NutrientsStatisticRepository,
    val selectedFoodCache: SelectedFoodCache
): ViewModel() {

    private val _selectedDate = MutableStateFlow(timeProvider.currentDate())

    val uiState: StateFlow<DiaryScreenUiState> = _selectedDate
        .flatMapLatest { date ->
            combine(
                foodDiaryRepository.getFoodToDiary(date),
                nutrientsStatisticRepository.getNutrientsStatistic(date),
                nutrientsStatisticRepository.getMealTypeStatistic(date)
            ) { foodList, nutrientStatistic, mealTypeStatistic ->
                DiaryScreenUiState.Success(
                    foodList = foodList,
                    nutrientStatistic = nutrientStatistic,
                    mealTypeStatistic = mealTypeStatistic
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DiaryScreenUiState.IsLoading
        )
    fun selectCurrentMeal(mealType: MealType?){
        if(mealType != null){
            selectedFoodCache.saveMealType(mealType)
        }
    }

    fun onDeleteFood(id: Int) {
        viewModelScope.launch {
            foodDiaryRepository.deleteFood(id)
        }
    }


    // Вся логика преобразования вынесена в чистую приватную функцию
    fun onDateSelected(newDate: LocalDate) {
        _selectedDate.value = newDate
        Log.d("DiaryScreenVm", "NEW DATE: ${_selectedDate.value}")
    }

}