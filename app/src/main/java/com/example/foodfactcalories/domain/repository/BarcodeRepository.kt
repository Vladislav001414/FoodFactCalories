package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.FoodItem

interface BarcodeRepository {
    suspend fun getBarcodeFoodInfo(barcode: String): Result<FoodItem>
}