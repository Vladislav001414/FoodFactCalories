package com.example.foodfactcalories.data.local.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(
    tableName = "cached_products",
)
data class CachedProductEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val image: String?,
)


