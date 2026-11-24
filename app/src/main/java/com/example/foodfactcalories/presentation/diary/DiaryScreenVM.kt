package com.example.foodfactcalories.presentation.diary

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.R
import com.example.foodfactcalories.data.cache.SelectedFoodCache
import com.example.foodfactcalories.domain.model.DiaryFoodItem
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import com.example.foodfactcalories.domain.repository.FoodDiaryRepository
import com.example.foodfactcalories.domain.util.SystemTimeProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject
import kotlin.toString


@OptIn(ExperimentalCoroutinesApi::class)

@HiltViewModel
class DiaryScreenVM @Inject constructor(
    val timeProvider: SystemTimeProvider,
    val foodDiaryRepository: FoodDiaryRepository,
    val selectedFoodCache: SelectedFoodCache
): ViewModel() {

    private val _selectedDate = MutableStateFlow(timeProvider.currentDate())

    // 2. Поток данных из репозитория (реагирует на смену даты)
    @OptIn(ExperimentalCoroutinesApi::class)
    private val foodListFlow: Flow<List<DiaryFoodItem>> = _selectedDate
        .flatMapLatest { date ->
            foodDiaryRepository.getFoodToDiary(date)
        }

    // 3. Итоговый UiState (собирает всё вместе и маппит в состояние экрана)
    val uiState: StateFlow<DiaryScannerUiState> =
        foodListFlow.mapLatest{foodList ->
            DiaryScannerUiState.Success(foodList)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiaryScannerUiState.IsLoading
    )

    fun selectCurrentMeal(mealType: MealType?){
        if(mealType != null){
            selectedFoodCache.saveMealType(mealType)
        }
    }

    // Вся логика преобразования вынесена в чистую приватную функцию
    fun onDateSelected(newDate: LocalDate) {
        _selectedDate.value = newDate
    }


    
}