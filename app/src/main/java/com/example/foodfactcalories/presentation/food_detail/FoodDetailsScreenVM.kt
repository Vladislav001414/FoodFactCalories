package com.example.foodfactcalories.presentation.food_detail

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.domain.layer.FoodRepository
import com.example.foodfactcalories.domain.model.FoodCategory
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
    private val savedStateHandle: SavedStateHandle
): ViewModel() {

    private val foodId: Int = checkNotNull(savedStateHandle["foodId"])
    private val category: String? = savedStateHandle["category"]
    private val _foodItem = MutableStateFlow<FoodItem?>(null)
    val foodItem: StateFlow<FoodItem?> = _foodItem


    init {
        getFoodInfo(foodId, category?: "")
    }
    fun getFoodInfo(id: Int, categorySegment: String){
        viewModelScope.launch {

            // Вызываем наш метод из репозитория, который летит в Spoonacular
            val result = repository.getFoodInfo(id, categorySegment)
            val foodUseCase = FoodNutrientsUseCase()
            val updateResult = result?.let{ item->
                val productWeight = foodUseCase.equalsProductWeight(item.protein, item.fat, item.carbs)
                item.copy(weight = productWeight)
            }

            _foodItem.value = updateResult
        }
    }

    fun equalsNutrients(weight: Int){
        viewModelScope.launch {
            val foodUseCase = FoodNutrientsUseCase()
            _foodItem.value = _foodItem.value?.let { item->

                val protein = foodUseCase.equalsNutrient(item.percentProtein, weight)
                val fat = foodUseCase.equalsNutrient(item.percentFat, weight)
                val carbs = foodUseCase.equalsNutrient(item.percentCarbs, weight)

                Log.d("FoodDetScVM", "${item.percentProtein},${item.percentFat},${item.percentCarbs}")
                item.copy(
                    weight = weight,
                    protein = protein,
                    fat = fat,
                    carbs = carbs
                )
            }
        }
    }
}