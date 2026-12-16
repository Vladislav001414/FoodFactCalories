package com.example.foodfactcalories.data.mappers

import com.example.foodfactcalories.data.local.entities.ScannedFoodEntity
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.FoodKey
import com.example.foodfactcalories.domain.model.MainFoodItem
import com.example.foodfactcalories.domain.model.ScannedFood


fun List<ScannedFoodEntity>.toMainFoodList(): List<MainFoodItem>{
    return this.map { item ->
        MainFoodItem(
            key = FoodKey.ScannedKey(item.barcode),
            name = item.foodName,
            image = item.imageUrl.orEmpty(),
        )
    }
}

fun ScannedFood.toScannedFoodEntity(): ScannedFoodEntity{
    return ScannedFoodEntity(
        foodName = this.foodName,
        weight = this.weight,
        kcal = this.kcal,
        protein = this.protein,
        fat = this.fat,
        carbohydrates = this.carbohydrates,
        imageUrl = this.imageUrl,
        barcode = this.barcode
    )
}

fun ScannedFoodEntity.toFoodItem(): FoodItem{
    return FoodItem(
        title = this.foodName,
        weight = this.weight,
        calories = this.kcal,
        protein = this.protein,
        fat = this.fat,
        carbs = this.carbohydrates,
        image = this.imageUrl,
    )
}

fun FoodItem.toScannedFood(barcode: String): ScannedFood{
    return ScannedFood(
        foodName = this.title,
        weight = this.weight,
        kcal = this.calories,
        protein = this.protein,
        fat = this.fat,
        carbohydrates = this.carbs,
        imageUrl = this.image,
        barcode = barcode
    )
}

