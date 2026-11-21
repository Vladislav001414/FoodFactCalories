package com.example.foodfactcalories.presentation.food_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.domain.layer.FoodRepository
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.presentation.useCases.FoodNutrientsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class FoodDetailsScreenVM @Inject constructor(
    private val repository: FoodRepository,
    private val savedStateHandle: SavedStateHandle,
    private val foodNutrientsUseCase: FoodNutrientsUseCase
): ViewModel() {

    private val foodId: Int = checkNotNull(savedStateHandle["foodId"])
    val imageUrl: String = checkNotNull(savedStateHandle["imageUrl"])

    val type: String = checkNotNull(savedStateHandle["type"])

    val barcode: String = checkNotNull(savedStateHandle["barcode"])
    private var baseFoodItem: FoodItem? = null
    private val _foodItem = MutableStateFlow<FoodItem?>(null)
    val foodItem: StateFlow<FoodItem?> = _foodItem


    init {
        if (type == "foodApi") {
            getFoodInfo(foodId)
        }
        else {
            getBarcodeFoodInfo(barcode)
        }
    }
    fun getFoodInfo(id: Int){
        viewModelScope.launch {

            // Вызываем наш метод из репозитория, который летит в Spoonacular
            val result = repository.getFoodInfo(id)
            baseFoodItem = result

            _foodItem.value = result?.copy(
                image = imageUrl
            )
            // При открытии экрана сразу считаем на стартовый вес (например, 100 г)
            recalculateNutrients(weight = 100)
        }
    }

    fun getBarcodeFoodInfo(barcode: String){
        viewModelScope.launch {
            val result = repository.getCachedProductByBarcode(barcode)

            baseFoodItem = result

            recalculateNutrients(weight = 100)
        }
    }

    fun onSliderValueChange(weight: Int) {
        recalculateNutrients(weight)
    }

    private fun recalculateNutrients(weight: Int) {
        val original = baseFoodItem ?: return
        _foodItem.value = original.copy(
            weight = weight,
            protein = foodNutrientsUseCase(original.protein, weight),
            fat = foodNutrientsUseCase(original.fat, weight),
            carbs = foodNutrientsUseCase(original.carbs, weight),
            calories = foodNutrientsUseCase(original.calories, weight)
        )
    }
}