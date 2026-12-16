package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.dao.FoodDao
import com.example.foodfactcalories.data.local.entities.FoodEntity
import com.example.foodfactcalories.data.mappers.mapToDiaryMainFoodList
import com.example.foodfactcalories.data.mappers.toFoodItem
import com.example.foodfactcalories.domain.model.DiaryMainFoodItem
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.repository.FoodDiaryRepository
import com.example.foodfactcalories.domain.usecase.DetermineMealTypeUseCase
import com.example.foodfactcalories.domain.util.TimeProvider
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class FoodDiaryRepositoryImpl @Inject constructor(
    private val foodDao: FoodDao,
    private val timeProvider: TimeProvider,
    private val determineMealTypeUseCase: DetermineMealTypeUseCase
): FoodDiaryRepository {
    override suspend fun addFoodToDairy(foodItem: FoodItem, mealType: MealType?, date: LocalDate?) {
        val time = timeProvider.currentTime()
        val date = date ?: timeProvider.currentDate()
        val mealType = mealType ?: determineMealTypeUseCase.invoke(time)
        val entity = FoodEntity(
            date = date,
            time = time,
            mealType = mealType,
            foodName = foodItem.title,
            weight = foodItem.weight,
            kcal = foodItem.calories,
            protein = foodItem.protein,
            fat = foodItem.fat,
            carbohydrates = foodItem.carbs,
            imageUrl = foodItem.image
        )
        foodDao.addFoodToDiary(entity)
    }

    override suspend fun updateFoodDiary(id: Int, foodItem: FoodItem) {
        foodDao.updateDiaryFood(id, foodItem.weight, foodItem.calories, foodItem.protein, foodItem.fat, foodItem.carbs )
    }

    override suspend fun getSingleFoodItem(id: Int): FoodItem {
        return foodDao.getSingleFoodItem(id).toFoodItem()
    }

    override suspend fun deleteFood(id: Int) {
        foodDao.deleteFood(id)
    }

    override fun getFoodToDiary(date: LocalDate): Flow<List<DiaryMainFoodItem>> {
        return foodDao.observeDiaryFoodToDate(date).map{ entities ->
            entities.mapToDiaryMainFoodList()
        }
    }
}