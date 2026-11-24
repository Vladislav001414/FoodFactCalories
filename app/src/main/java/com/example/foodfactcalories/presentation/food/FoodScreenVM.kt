package com.example.foodfactcalories.presentation.food

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.data.cache.SelectedFoodCache
import com.example.foodfactcalories.domain.repository.FoodRepository
import com.example.foodfactcalories.domain.model.MainFoodItem
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FoodScreenVM @Inject constructor(
    private val repository: FoodRepository,
    private val selectedFoodCache: SelectedFoodCache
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

    fun saveSelectedProduct(id: Int, image: String){
        selectedFoodCache.save(SelectedFoodPayload.ApiProduct(foodId = id, imageUrl = image))
    }

}