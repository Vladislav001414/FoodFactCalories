package com.example.foodfactcalories.presentation.food_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.repository.BarcodeRepository
import com.example.foodfactcalories.domain.repository.FoodDiaryRepository
import com.example.foodfactcalories.domain.repository.FoodRepository
import com.example.foodfactcalories.domain.usecase.FoodNutrientsUseCase
import com.example.foodfactcalories.presentation.diary.toFoodItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject


@HiltViewModel
class FoodDetailsScreenVM @Inject constructor(
    private val foodRepository: FoodRepository,
    private val foodDiaryRepository: FoodDiaryRepository,
    private val foodNutrientsUseCase: FoodNutrientsUseCase,
    private val barcodeRepository: BarcodeRepository,

    savedStateHandle: SavedStateHandle,
): ViewModel() {

    val route = savedStateHandle.toRoute<FoodDetailRoute>()

    val date: LocalDate = route.dateIso?.let(LocalDate::parse) ?: LocalDate.now()
    val mealType: MealType? = route.mealType
    private val _uiState = MutableStateFlow<FoodDetailsUiState>(FoodDetailsUiState.Error("test"))
    val uiState: StateFlow<FoodDetailsUiState> = _uiState.asStateFlow()


    init {
        when (route.source) {
            FoodSource.API_PRODUCT -> {
                // Идем в сеть за деталями по ID
                if (route.foodId != null) {
                    getFoodInfo(
                        id = route.foodId,
                        imageUrl = route.imageUrl
                    )
                }
                else {
                    _uiState.value = FoodDetailsUiState.Error("Данные не найдены")
                }
            }
            FoodSource.SCANNED_BARCODE -> {
                // Сразу показываем готовый объект без загрузки!
                val barcode = route.barcode
                if(barcode != null) {
                    getBarcodeFoodInfo(barcode)
                }
                else {
                    _uiState.value = FoodDetailsUiState.Error("Данные не найдены")
                }
            }
            FoodSource.DIARY_EDIT -> {
                val id = route.diaryItemId
                if (id != null) {
                    openFoodEditor(id)
                }
                else {
                    _uiState.value = FoodDetailsUiState.Error("Данные не найдены")
                }
            }


        }

    }
    fun getFoodInfo(id: Int, imageUrl: String?){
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

    fun getBarcodeFoodInfo(barcode: String){
        viewModelScope.launch {

            barcodeRepository.getBarcodeFoodInfo(barcode)
                .onSuccess { item ->
                    _uiState.value = FoodDetailsUiState.Success(
                        baseFood = item,
                        currentFood = item
                    )
                    recalculateNutrients(weight = 100)
                }
                .onFailure {
                    _uiState.value = FoodDetailsUiState.Error("Данные не найдены")
                }
        }
    }

    fun openFoodEditor(id: Int){
        viewModelScope.launch {

            val item = foodDiaryRepository.getSingleFoodItem(id).toFoodItem()
            _uiState.value = FoodDetailsUiState.Success(
                baseFood = item,
                currentFood = item
            )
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
            protein = foodNutrientsUseCase(original.protein, original.weight, weight),
            fat = foodNutrientsUseCase(original.fat, original.weight, weight),
            carbs = foodNutrientsUseCase(original.carbs, original.weight, weight),
            calories = foodNutrientsUseCase(original.calories, original.weight, weight)
        )

        // Обновляем только currentFood, сохраняя baseFood нетронутым
        _uiState.value = currentState.copy(currentFood = updatedFood)
    }

    fun saveFoodDetails() {

        val id = route.diaryItemId
        if (route.source == FoodSource.DIARY_EDIT && id != null){
            updateFoodDiary(id)
        }
        else{
            addFoodToDiary()
        }
    }

    fun updateFoodDiary(id: Int) {

        val currentState = _uiState.value as? FoodDetailsUiState.Success ?: return
        val food = currentState.currentFood
        viewModelScope.launch {
            foodDiaryRepository.updateFoodDiary(id, food)
        }
    }

    fun addFoodToDiary() {
        // 1. Проверяем, что сейчас экран в состоянии Success (данные точно загружены)
        val currentState = _uiState.value as? FoodDetailsUiState.Success ?: return

        // 2. Достаем готовый не-null объект!
        val food = currentState.currentFood

        viewModelScope.launch {

            foodDiaryRepository.addFoodToDairy(food, mealType, date)
        }
    }
}