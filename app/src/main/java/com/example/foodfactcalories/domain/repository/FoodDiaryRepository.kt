package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.DiaryFoodItem
import com.example.foodfactcalories.domain.model.DiaryMainFoodItem
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.MealType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface FoodDiaryRepository {
    suspend fun addFoodToDairy(foodItem: FoodItem, mealType: MealType?, date: LocalDate?)

    suspend fun updateFoodDiary(id: Int, foodItem: FoodItem)

    suspend fun getSingleFoodItem(id: Int): FoodItem

    suspend fun deleteFood(id: Int)
    fun getFoodToDiary(date: LocalDate): Flow<List<DiaryMainFoodItem>>

}