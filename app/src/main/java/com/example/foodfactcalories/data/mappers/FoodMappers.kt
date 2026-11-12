package com.example.foodfactcalories.data.mappers

import androidx.compose.ui.Modifier
import com.example.foodfactcalories.data.remote.dto.FoodInformationResponseDto
import com.example.foodfactcalories.domain.model.FoodItem
import kotlin.collections.emptyList

fun FoodInformationResponseDto.toDomainFoodItem(): FoodItem {
    // Безопасно достаем список нутриентов, если его нет — берем пустой список
    val nutrientList = this.nutrition?.nutrients ?: emptyList()
    val percentNutrients = this.nutrition?.percentNutrients

    // Ищем каждый нутриент по его имени (игнорируя регистр букв)
    val caloriesItem = nutrientList.find { it.name.equals("Calories", ignoreCase = true) }
    val proteinItem = nutrientList.find { it.name.equals("Protein", ignoreCase = true) }
    val fatItem = nutrientList.find { it.name.equals("Fat", ignoreCase = true) }
    val carbsItem = nutrientList.find { it.name.equals("Carbohydrates", ignoreCase = true) }

    // Собираем чистую модель приложения, округляя Double (например, 452.5) до целого Int (453 ккал)
    return FoodItem(
        title = this.name,
        weight = 0,
        calories = caloriesItem?.amount ?: 0.0,
        protein = proteinItem?.amount ?: 0.0,
        fat = fatItem?.amount ?: 0.0,
        carbs = carbsItem?.amount ?: 0.0,
        percentProtein = percentNutrients?.percentProtein ?: 0.0,
        percentFat = percentNutrients?.percentFat ?: 0.0,
        percentCarbs = percentNutrients?.percentCarbs ?: 0.0
    )
}
