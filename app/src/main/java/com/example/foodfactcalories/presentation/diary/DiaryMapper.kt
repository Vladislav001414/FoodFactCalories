package com.example.foodfactcalories.presentation.diary

import androidx.room3.PrimaryKey
import com.example.foodfactcalories.data.local.entities.FoodEntity
import com.example.foodfactcalories.domain.model.DiaryFoodItem
import com.example.foodfactcalories.domain.model.DiaryMainFoodItem
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.MealType
import java.time.LocalDate
import java.time.LocalTime
import kotlin.String
import kotlin.math.roundToInt

fun List<DiaryFoodItem>.toMainFoodItems(targetMealType: MealType): List<DiaryMainFoodItem> {
    return this
        .filter { it.mealType == targetMealType }
        .map{ item ->
            DiaryMainFoodItem(
                id = item.id, // Если в DiaryFoodItem появится свой id, лучше использовать его
                title = item.title,
                image = item.image.orEmpty(), // Заменяем null на ""
                calories = item.calories.roundToInt()
            )
        }
}

fun DiaryFoodItem.toFoodItem(): FoodItem{
    val item = FoodItem(
                title = this.title,
                image = this.image,
                weight = this.weight,
                calories = this.calories,
                protein = this.protein,
                fat = this.fat,
                carbs = this.carbs
            )
    return item
}


