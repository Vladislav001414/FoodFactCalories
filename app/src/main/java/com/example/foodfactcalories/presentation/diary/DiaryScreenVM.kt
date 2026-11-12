package com.example.foodfactcalories.presentation.diary

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject


@HiltViewModel
class DiaryScreenVM @Inject constructor(

): ViewModel() {

    private val _uiState = MutableStateFlow<String>("Введите продукт для поиска")
    val uiState: StateFlow<String> = _uiState
}