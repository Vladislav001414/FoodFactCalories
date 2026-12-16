package com.example.foodfactcalories.data.mappers

import com.example.foodfactcalories.data.local.entities.FoodEntity
import com.example.foodfactcalories.data.remote.dto.BarcodeFoodInfo
import com.example.foodfactcalories.data.remote.dto.FoodInformationResponseDto
import com.example.foodfactcalories.domain.model.DiaryFoodItem
import com.example.foodfactcalories.domain.model.DiaryMainFoodItem
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.model.MealTypeStatistic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

fun FoodInformationResponseDto.toDomainFoodItem(): FoodItem {
    // Безопасно достаем список нутриентов, если его нет — берем пустой список
    val nutrientList = this.nutrition?.nutrients ?: emptyList()
    val weightPerServings = this.nutrition?.weightPerServing

    // Ищем каждый нутриент по его имени (игнорируя регистр букв)
    val caloriesItem = nutrientList.find { it.name.equals("Calories", ignoreCase = true) }
    val proteinItem = nutrientList.find { it.name.equals("Protein", ignoreCase = true) }
    val fatItem = nutrientList.find { it.name.equals("Fat", ignoreCase = true) }
    val carbsItem = nutrientList.find { it.name.equals("Carbohydrates", ignoreCase = true) }

        // Собираем чистую модель приложения, округляя Double (например, 452.5) до целого Int (453 ккал)
    return FoodItem(
        title = this.name,
        null,
        weight = weightPerServings?.weight?: 100,
        calories = caloriesItem?.amount ?: 0.0,
        protein = proteinItem?.amount ?: 0.0,
        fat = fatItem?.amount ?: 0.0,
        carbs = carbsItem?.amount ?: 0.0,

    )
}
fun BarcodeFoodInfo.toDomainBarcodeFoodItem(): FoodItem {
    val fullName = if (!brands.isNullOrBlank() && !productName.isNullOrBlank()) {
        "$productName ($brands)"
    } else {
        productName ?: "Неизвестный продукт"
    }

    return FoodItem(
        title = fullName,
        image = imageFrontUrl,
        weight = 100,
        calories = nutriments?.calories100g ?: 0.0,
        protein = nutriments?.proteins100g ?: 0.0,
        fat = nutriments?.fat100g ?: 0.0,
        carbs = nutriments?.carbs100g ?: 0.0
    )
}

fun List<FoodEntity>.mapToDiaryMainFoodList(): List<DiaryMainFoodItem> {
    return this.map { item ->
        DiaryMainFoodItem(
            id = item.id,
            title = item.foodName,
            image = item.imageUrl.orEmpty(),
            calories = item.kcal.toInt(),
            mealType = item.mealType,
        )
    }
}

fun FoodEntity.toFoodItem(): FoodItem {
    return FoodItem(
            title = this.foodName,
            image = this.imageUrl,
            weight = this.weight,
            calories = this.kcal,
            protein = this.protein,
            fat = this.fat,
            carbs = this.carbohydrates
        )
}

fun List<FoodEntity>.toMealTypeStatistic(mealType: MealType): Int{
    return this.filter { it.mealType == mealType }.sumOf { it.kcal }.toInt()
}
