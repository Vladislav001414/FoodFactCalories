package com.example.foodfactcalories.presentation.diary

import com.example.foodfactcalories.domain.model.DiaryFoodItem
import com.example.foodfactcalories.domain.model.DiaryMainFoodItem
import com.example.foodfactcalories.domain.model.MealType

fun List<DiaryFoodItem>.toMainFoodItems(targetMealType: MealType): List<DiaryMainFoodItem> {
    return this
        .filter { it.mealType == targetMealType }
        .map{ item ->
            DiaryMainFoodItem(
                id = item.id, // Если в DiaryFoodItem появится свой id, лучше использовать его
                title = item.title,
                image = item.image.orEmpty(), // Заменяем null на ""
                calories = item.calories
            )
        }
}
