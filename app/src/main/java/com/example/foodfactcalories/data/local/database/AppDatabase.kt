package com.example.foodfactcalories.data.local.database

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.foodfactcalories.data.local.dao.FoodDao
import com.example.foodfactcalories.data.local.dao.NutrientStatisticDao
import com.example.foodfactcalories.data.local.dao.ScannedFoodDao
import com.example.foodfactcalories.data.local.dao.WaterDao
import com.example.foodfactcalories.data.local.dao.WaterStatisticDao
import com.example.foodfactcalories.data.local.entities.FoodEntity
import com.example.foodfactcalories.data.local.entities.NutrientStatisticEntity
import com.example.foodfactcalories.data.local.entities.ScannedFoodEntity
import com.example.foodfactcalories.data.local.entities.WaterEntity
import com.example.foodfactcalories.data.local.entities.WaterStatisticEntity

@Database(
    entities = [FoodEntity::class, NutrientStatisticEntity::class, WaterEntity::class, WaterStatisticEntity::class, ScannedFoodEntity::class],
    version = 3,
    exportSchema = false // В продакшене лучше true для отслеживания миграций
)
@ColumnTypeConverters(DateTimeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun foodDao(): FoodDao
    abstract fun nutrientStatisticDao(): NutrientStatisticDao

    abstract fun waterDao(): WaterDao
    abstract fun waterStatisticDao(): WaterStatisticDao

    abstract fun scannedFoodDao(): ScannedFoodDao

    companion object {
        const val DATABASE_NAME = "food_fact_calories_db"
    }
}
