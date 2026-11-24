package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.MainFoodItem

interface FoodRepository {
    suspend fun getFoodList() : List<MainFoodItem>

    suspend fun getFoodInfo(id: Int): FoodItem?
}