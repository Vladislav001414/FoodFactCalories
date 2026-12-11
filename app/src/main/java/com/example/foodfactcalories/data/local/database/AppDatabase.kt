package com.example.foodfactcalories.data.local.database

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.foodfactcalories.data.local.dao.FoodDao
import com.example.foodfactcalories.data.local.dao.NutrientStatisticDao
import com.example.foodfactcalories.data.local.entities.FoodEntity
import com.example.foodfactcalories.data.local.entities.NutrientStatisticEntity

@Database(
    entities = [FoodEntity::class, NutrientStatisticEntity::class],
    version = 2,
    exportSchema = false // В продакшене лучше true для отслеживания миграций
)
@ColumnTypeConverters(DateTimeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun foodDao(): FoodDao
    abstract fun nutrientStatisticDao(): NutrientStatisticDao

    companion object {
        const val DATABASE_NAME = "food_fact_calories_db"
    }
}
