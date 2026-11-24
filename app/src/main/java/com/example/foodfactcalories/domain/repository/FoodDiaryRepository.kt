package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.DiaryFoodItem
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.MealType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface FoodDiaryRepository {
    suspend fun addFoodToDairy(foodItem: FoodItem, mealType: MealType?)

    fun getFoodToDiary(date: LocalDate): Flow<List<DiaryFoodItem>>
}