package com.example.foodfactcalories.data.mappers

import com.example.foodfactcalories.data.local.database.Relation.ProductWithNutrients
import com.example.foodfactcalories.data.local.entities.CachedProductEntity
import com.example.foodfactcalories.data.local.entities.CachedProductNutrientsEntity
import com.example.foodfactcalories.data.local.entities.FoodEntity
import com.example.foodfactcalories.data.local.entities.ScannedFoodEntity
import com.example.foodfactcalories.data.remote.dto.BarcodeFoodInfo
import com.example.foodfactcalories.data.remote.dto.FoodInformationResponseDto
import com.example.foodfactcalories.data.remote.dto.SpoonacularSearchResponse
import com.example.foodfactcalories.domain.model.DiaryMainFoodItem
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.FoodKey
import com.example.foodfactcalories.domain.model.MainFoodItem
import com.example.foodfactcalories.domain.model.MealType

fun FoodInformationResponseDto.toDomainFoodItem(): FoodItem {

    val nutrientList = this.nutrition?.nutrients ?: emptyList()
    val weightPerServings = this.nutrition?.weightPerServing


    val caloriesItem = nutrientList.find { it.name.equals("Calories", ignoreCase = true) }
    val proteinItem = nutrientList.find { it.name.equals("Protein", ignoreCase = true) }
    val fatItem = nutrientList.find { it.name.equals("Fat", ignoreCase = true) }
    val carbsItem = nutrientList.find { it.name.equals("Carbohydrates", ignoreCase = true) }


    return FoodItem(
        title = this.name,
        image = null,
        weight = weightPerServings?.weight?: 100,
        calories = caloriesItem?.amount ?: 0.0,
        protein = proteinItem?.amount ?: 0.0,
        fat = fatItem?.amount ?: 0.0,
        carbs = carbsItem?.amount ?: 0.0,
    )
}

fun FoodInformationResponseDto.toCachedNutrientsEntity(id: Int): CachedProductNutrientsEntity {

    val nutrientList = this.nutrition?.nutrients ?: emptyList()


    val caloriesItem = nutrientList.find { it.name.equals("Calories", ignoreCase = true) }
    val proteinItem = nutrientList.find { it.name.equals("Protein", ignoreCase = true) }
    val fatItem = nutrientList.find { it.name.equals("Fat", ignoreCase = true) }
    val carbsItem = nutrientList.find { it.name.equals("Carbohydrates", ignoreCase = true) }

    return CachedProductNutrientsEntity(
        productId = id,
        kcalPer100g = caloriesItem?.amount ?: 0.0,
        proteinPer100g = proteinItem?.amount ?: 0.0,
        fatPer100g = fatItem?.amount ?: 0.0,
        carbsPer100g = carbsItem?.amount ?: 0.0,
        )
}

fun SpoonacularSearchResponse.toCachedProductEntity() : List<CachedProductEntity>{
    return this.results.map { dto ->
        val imageUrl = "https://img.spoonacular.com/ingredients_250x250/${dto.image}"
        CachedProductEntity(
            id = dto.id,
            name = dto.title,
            image = imageUrl,
        )
    }
}

fun List<CachedProductEntity>.toMainFoodItemList(): List<MainFoodItem> {

    return map { item ->
        MainFoodItem(
            key = FoodKey.ApiKey(item.id),
            name = item.name,
            image = item.image.orEmpty()
        )
    }
}

fun BarcodeFoodInfo.toScannedFoodEntity(barcode: String): ScannedFoodEntity {
    val fullName = if (!brands.isNullOrBlank() && !productName.isNullOrBlank()) {
        "$productName ($brands)"
    } else {
        productName ?: ""
    }

    return ScannedFoodEntity(
        foodName = fullName,
        weight = 100,
        kcal = nutriments?.calories100g ?: 0.0,
        protein = nutriments?.proteins100g ?: 0.0,
        fat = nutriments?.fat100g ?: 0.0,
        carbohydrates = nutriments?.carbs100g ?: 0.0,
        imageUrl = imageFrontUrl,
        barcode = barcode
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
        carbs = this.carbohydrates,
        )
}

fun List<FoodEntity>.toMealTypeStatistic(mealType: MealType): Int{
    return this.filter { it.mealType == mealType }.sumOf { it.kcal }.toInt()
}

fun ProductWithNutrients.toDomainFoodItem(): FoodItem? {
    val n = this.nutrients ?: return null
    return FoodItem(
        title = this.product.name,
        image = this.product.image,
        weight = 100,
        calories = n.kcalPer100g,
        protein = n.proteinPer100g,
        fat = n.fatPer100g,
        carbs = n.carbsPer100g,
    )
}

