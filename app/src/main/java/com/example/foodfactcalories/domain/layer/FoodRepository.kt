package com.example.foodfactcalories.domain.layer

import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.MainFoodItem
import com.google.mlkit.vision.barcode.common.Barcode

interface FoodRepository {
    suspend fun getFoodList() : List<MainFoodItem>

    suspend fun getFoodInfo(id: Int): FoodItem?

    suspend fun getBarcodeFoodInfo(barcode: String): Result<Unit>

    suspend fun getCachedProductByBarcode(barcode: String): FoodItem?
}