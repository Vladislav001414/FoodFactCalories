package com.example.foodfactcalories.presentation.food

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.foodfactcalories.domain.model.MainFoodItem
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.repository.FoodRepository
import com.example.foodfactcalories.domain.repository.ScannedFoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class FoodScreenVM @Inject constructor(
    private val foodRepository: FoodRepository,
    private val scannedFoodRepository: ScannedFoodRepository,
    savedStateHandle: SavedStateHandle,
): ViewModel() {

    // Состояние экрана: список продуктов, который мы покажем в Compose

    private val route = savedStateHandle.toRoute<FoodRoute>()

    val mealType: MealType? = route.mealType
    val date: LocalDate? = route.dateIso?.let { LocalDate.parse(it) }
    private val _selectedTab = MutableStateFlow(FoodTab.API)
    private val _apiFood = MutableStateFlow<List<MainFoodItem>>(emptyList())
    private val _isApiLoading = MutableStateFlow(false)

    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FoodScreenUiState> = combine(
        _selectedTab,
        _apiFood,
        scannedFoodRepository.getScannedFoodList()
    ){ tab, foodListApi, scannedFoodList ->

        FoodScreenUiState.Success(
            tab,
            foodListApi,
            scannedFoodList
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FoodScreenUiState.IsLoading
    )

    init {
        loadApiFood()
    }

    fun selectTab(tab: FoodTab) {
        _selectedTab.value = tab
    }

    fun loadApiFood() {
        viewModelScope.launch {
            _isApiLoading.value = true
            _error.value = null
            try {
                _apiFood.value = foodRepository.getFoodList()
            } catch (e: Exception) {
                _error.value = e.message ?: "Ошибка загрузки"
            } finally {
                _isApiLoading.value = false
            }
        }
    }
}