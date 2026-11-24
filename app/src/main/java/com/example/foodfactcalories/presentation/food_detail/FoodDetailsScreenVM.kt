package com.example.foodfactcalories.presentation.food_detail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.data.cache.SelectedFoodCache
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import com.example.foodfactcalories.domain.repository.FoodDiaryRepository
import com.example.foodfactcalories.domain.repository.FoodRepository
import com.example.foodfactcalories.domain.usecase.FoodNutrientsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class FoodDetailsScreenVM @Inject constructor(
    private val foodRepository: FoodRepository,
    private val foodDiaryRepository: FoodDiaryRepository,
    private val selectedFoodCache: SelectedFoodCache,
    private val savedStateHandle: SavedStateHandle,
    private val foodNutrientsUseCase: FoodNutrientsUseCase,
): ViewModel() {
    val type: String = checkNotNull(savedStateHandle["type"])
    private val _uiState = MutableStateFlow<FoodDetailsUiState>(FoodDetailsUiState.Error("test"))
    val uiState: StateFlow<FoodDetailsUiState> = _uiState.asStateFlow()


    init {
        Log.d("FoodDetailsScreenVM", "TEST: ${selectedFoodCache.get()}")
        when (val payload = selectedFoodCache.get()) {
            is SelectedFoodPayload.ApiProduct -> {
                // Идем в сеть за деталями по ID
                getFoodInfo(payload.foodId, payload.imageUrl)
            }
            is SelectedFoodPayload.ScannedBarcode -> {
                // Сразу показываем готовый объект без загрузки!
                getBarcodeFoodInfo(payload.foodItem)
            }
            null -> {
                _uiState.value = FoodDetailsUiState.Error("Данные не найдены")
            }


        }

    }
    fun getFoodInfo(id: Int, imageUrl: String){
        viewModelScope.launch {

            // Вызываем наш метод из репозитория, который летит в Spoonacular
            val result = foodRepository.getFoodInfo(id)
            if (result != null) {

                val item = result.copy(image = imageUrl)
                _uiState.value = FoodDetailsUiState.Success(
                    baseFood = item,
                    currentFood = item
                )
                // При открытии экрана сразу считаем на стартовый вес (например, 100 г)
                recalculateNutrients(weight = 100)
            }
        }
    }

    fun getBarcodeFoodInfo(item: FoodItem){
        viewModelScope.launch {

            _uiState.value = FoodDetailsUiState.Success(
                baseFood = item,
                currentFood = item
            )

            recalculateNutrients(weight = 100)
        }
    }

    fun onSliderValueChange(weight: Int) {
        recalculateNutrients(weight)
    }

    private fun recalculateNutrients(weight: Int) {
        val currentState = _uiState.value as? FoodDetailsUiState.Success ?: return
        val original = currentState.baseFood // Берем эталон прямо из состояния!

        val updatedFood = original.copy(
            weight = weight,
            protein = foodNutrientsUseCase(original.protein, weight),
            fat = foodNutrientsUseCase(original.fat, weight),
            carbs = foodNutrientsUseCase(original.carbs, weight),
            calories = foodNutrientsUseCase(original.calories, weight)
        )

        // Обновляем только currentFood, сохраняя baseFood нетронутым
        _uiState.value = currentState.copy(currentFood = updatedFood)
    }

    fun addFoodToDiary() {
        // 1. Проверяем, что сейчас экран в состоянии Success (данные точно загружены)
        val currentState = _uiState.value as? FoodDetailsUiState.Success ?: return

        // 2. Достаем готовый не-null объект!
        val food = currentState.currentFood

        viewModelScope.launch {

            val mealType = selectedFoodCache.getMealType()
            foodDiaryRepository.addFoodToDairy(food, mealType)
        }
    }
}