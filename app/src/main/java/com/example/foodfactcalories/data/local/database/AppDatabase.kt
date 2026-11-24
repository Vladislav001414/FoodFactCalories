package com.example.foodfactcalories.data.local.database

import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.foodfactcalories.data.local.dao.FoodDao
import com.example.foodfactcalories.data.local.entities.FoodEntity

@Database(
    entities = [FoodEntity::class],
    version = 1,
    exportSchema = false // В продакшене лучше true для отслеживания миграций
)
@ColumnTypeConverters(DateTimeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun foodDao(): FoodDao

    companion object {
        const val DATABASE_NAME = "food_fact_calories_db"
    }
}
