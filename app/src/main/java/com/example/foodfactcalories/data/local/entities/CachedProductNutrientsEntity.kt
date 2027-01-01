package com.example.foodfactcalories.data.local.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "cached_product_nutrients")
data class CachedProductNutrientsEntity(
    @PrimaryKey val productId: Int,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val fatPer100g: Double,
    val carbsPer100g: Double,
)