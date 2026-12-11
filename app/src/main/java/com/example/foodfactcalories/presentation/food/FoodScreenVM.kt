package com.example.foodfactcalories.presentation.food

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.foodfactcalories.domain.model.MainFoodItem
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.repository.FoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class FoodScreenVM @Inject constructor(
    private val repository: FoodRepository,
    savedStateHandle: SavedStateHandle,
): ViewModel() {

    // Состояние экрана: список продуктов, который мы покажем в Compose

    private val route = savedStateHandle.toRoute<FoodRoute>()

    val mealType: MealType? = route.mealType
    val date: LocalDate? = route.dateIso?.let { LocalDate.parse(it) }
    private val _foodList = MutableStateFlow<List<MainFoodItem>>(emptyList())
    val foodList: StateFlow<List<MainFoodItem>> = _foodList.asStateFlow()

    // Состояние загрузки (чтобы показывать крутилку ProgressBar)
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadInitialFood()
    }

    private fun loadInitialFood() {
        viewModelScope.launch {
            _isLoading.value = true

            val result = repository.getFoodList()


            _foodList.value = result
            _isLoading.value = false
        }
    }

}