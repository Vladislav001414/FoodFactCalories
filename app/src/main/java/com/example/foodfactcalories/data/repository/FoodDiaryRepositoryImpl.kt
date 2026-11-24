package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.dao.FoodDao
import com.example.foodfactcalories.data.local.entities.FoodEntity
import com.example.foodfactcalories.data.mappers.mapToDiaryFoodList
import com.example.foodfactcalories.domain.model.DiaryFoodItem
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
    override suspend fun addFoodToDairy(foodItem: FoodItem, mealType: MealType?) {
        val date = timeProvider.currentDate()
        val time = timeProvider.currentTime()
        val mealType = mealType ?: determineMealTypeUseCase.invoke(time)
        val entity = FoodEntity(
            id = null,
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

    override fun getFoodToDiary(date: LocalDate): Flow<List<DiaryFoodItem>> {
        return foodDao.getDiaryFoodToDate(date).map{ entities ->
            entities.mapToDiaryFoodList()
        }
    }
}