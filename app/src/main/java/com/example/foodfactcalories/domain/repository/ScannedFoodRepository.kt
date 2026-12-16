package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.MainFoodItem
import com.example.foodfactcalories.domain.model.ScannedFood
import com.example.foodfactcalories.domain.model.ScannedMainFoodItem
import kotlinx.coroutines.flow.Flow

interface ScannedFoodRepository {

    suspend fun addScannedFood(scannedFood: ScannedFood)

    fun getScannedFoodList(): Flow<List<MainFoodItem>>
}