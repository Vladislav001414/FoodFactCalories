package com.example.foodfactcalories.presentation.food

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.domain.layer.FoodRepository
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.MainFoodItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FoodScreenVM @Inject constructor(
    private val repository: FoodRepository
): ViewModel() {

    // Состояние экрана: список продуктов, который мы покажем в Compose
    private val _foodList = MutableStateFlow<List<MainFoodItem>>(emptyList())
    val foodList: StateFlow<List<MainFoodItem>> = _foodList.asStateFlow()

    // Состояние загрузки (чтобы показывать крутилку ProgressBar)
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        // Вызываем загрузку «всего подряд» сразу при создании ViewModel (при старте экрана)
        loadInitialFood()
    }

    private fun loadInitialFood() {
        viewModelScope.launch {
            _isLoading.value = true

            // Вызываем наш метод из репозитория, который летит в Spoonacular
            val result = repository.getFoodList()


            _foodList.value = result
            _isLoading.value = false
        }
    }

}