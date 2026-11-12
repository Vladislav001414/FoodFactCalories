package com.example.foodfactcalories.presentation.recipes

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class RecipesScreenVM @Inject constructor(

): ViewModel() {
    private val _uiState = MutableStateFlow<String>("Введите продукт для поиска")
    val uiState: StateFlow<String> = _uiState
}