package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.MainFoodItem
import kotlinx.coroutines.flow.Flow

interface FoodRepository {
    fun getFoodList() : Flow<List<MainFoodItem>>

    suspend fun getFoodInfo(id: Int): Result<FoodItem>
    suspend fun searchAndCacheFromApi(query: String)
}