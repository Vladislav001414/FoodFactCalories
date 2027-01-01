package com.example.foodfactcalories.data.local.database.Relation

import androidx.room3.Embedded
import androidx.room3.Relation
import com.example.foodfactcalories.data.local.entities.CachedProductEntity
import com.example.foodfactcalories.data.local.entities.CachedProductNutrientsEntity

data class ProductWithNutrients(
    @Embedded
    val product: CachedProductEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["productId"]
    )
    val nutrients: CachedProductNutrientsEntity?
)
