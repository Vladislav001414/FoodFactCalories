package com.example.foodfactcalories.presentation.food_detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.repository.BarcodeRepository
import com.example.foodfactcalories.domain.repository.FoodDiaryRepository
import com.example.foodfactcalories.domain.repository.FoodRepository
import com.example.foodfactcalories.domain.repository.SettingsDataStoreRepository
import com.example.foodfactcalories.domain.usecase.FoodNutrientsUseCase
import com.example.foodfactcalories.presentation.util.UiError
import com.example.foodfactcalories.presentation.util.toUiError
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException


@HiltViewModel
class FoodDetailsScreenVM @Inject constructor(
    private val foodRepository: FoodRepository,
    private val foodDiaryRepository: FoodDiaryRepository,
    private val foodNutrientsUseCase: FoodNutrientsUseCase,
    private val barcodeRepository: BarcodeRepository,
    private val settingsDataStoreRepository: SettingsDataStoreRepository,
    savedStateHandle: SavedStateHandle,
): ViewModel() {

    private val route = savedStateHandle.toRoute<FoodDetailRoute>()

    private val date: LocalDate = route.dateIso?.let(LocalDate::parse) ?: LocalDate.now()
    private val mealType: MealType? = route.mealType
    private val _uiState = MutableStateFlow<FoodDetailsUiState>(FoodDetailsUiState.Loading)
    val uiState: StateFlow<FoodDetailsUiState> = combine(
        _uiState,
        settingsDataStoreRepository.getUnit()){
        state, unit ->
        if (state is FoodDetailsUiState.Success) {
            state.copy(unit = unit)
        } else {
            state
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FoodDetailsUiState.Loading
    )



    init {
        loadInitialData()
    }
    fun loadInitialData() {
        _uiState.value = FoodDetailsUiState.Loading
        when (route.source) {
            FoodSource.API_PRODUCT -> {
                if (route.foodId != null) {
                    getFoodInfo(id = route.foodId, imageUrl = route.imageUrl, )
                } else {
                    _uiState.value = FoodDetailsUiState.Error(UiError.NOT_FOUND)
                }
            }
            FoodSource.SCANNED_BARCODE -> {
                val barcode = route.barcode
                if (barcode != null) {
                    getBarcodeFoodInfo(barcode)
                } else {
                    _uiState.value = FoodDetailsUiState.Error(UiError.NOT_FOUND)
                }
            }
            FoodSource.DIARY_EDIT -> {
                val id = route.diaryItemId
                if (id != null) {
                    openFoodEditor(id)
                } else {
                    _uiState.value = FoodDetailsUiState.Error(UiError.NOT_FOUND)
                }
            }
        }
    }
    private fun getFoodInfo(id: Int, imageUrl: String?) {
        viewModelScope.launch {
            foodRepository.getFoodInfo(id)
                .onSuccess { result ->
                    val item = result.copy(image = imageUrl)
                    _uiState.value = FoodDetailsUiState.Success(
                        baseFood = item,
                        currentFood = item
                    )
                    recalculateNutrients(weight = 100)
                }
                .onFailure { throwable ->
                    _uiState.value = FoodDetailsUiState.Error(throwable.toUiError())
                }
        }
    }

    private fun getBarcodeFoodInfo(barcode: String) {
        viewModelScope.launch {
            barcodeRepository.getBarcodeFoodInfo(barcode)
                .onSuccess { item ->
                    _uiState.value = FoodDetailsUiState.Success(
                        baseFood = item,
                        currentFood = item
                    )
                    recalculateNutrients(weight = 100)
                }
                .onFailure { throwable ->
                    _uiState.value = FoodDetailsUiState.Error(throwable.toUiError())
                }
        }
    }

    private fun openFoodEditor(id: Int) {
        viewModelScope.launch {

            try {
                val item = foodDiaryRepository.getSingleFoodItem(id)
                _uiState.value = FoodDetailsUiState.Success(
                    baseFood = item,
                    currentFood = item
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = FoodDetailsUiState.Error(UiError.NOT_FOUND)
            }
        }
    }

    fun onSliderValueChange(sliderValue: Int) {
        recalculateNutrients(sliderValue)
    }

    private fun recalculateNutrients(weight: Int) {
        val currentState = _uiState.value as? FoodDetailsUiState.Success ?: return
        val original = currentState.baseFood

        val updatedFood = original.copy(
            weight = weight,
            protein = foodNutrientsUseCase(original.protein, original.weight, weight),
            fat = foodNutrientsUseCase(original.fat, original.weight, weight),
            carbs = foodNutrientsUseCase(original.carbs, original.weight, weight),
            calories = foodNutrientsUseCase(original.calories, original.weight, weight)
        )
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
        val currentState = _uiState.value as? FoodDetailsUiState.Success ?: return

        val food = currentState.currentFood

        viewModelScope.launch {

            foodDiaryRepository.addFoodToDairy(food, mealType, date)
        }
    }
}