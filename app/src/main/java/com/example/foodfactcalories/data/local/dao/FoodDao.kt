package com.example.foodfactcalories.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.foodfactcalories.data.local.entities.FoodEntity
import com.example.foodfactcalories.domain.model.DiaryFoodItem
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.Date

@Dao
interface FoodDao {

    @Insert
    suspend fun addFoodToDiary(food: FoodEntity)

    @Query("SELECT * FROM foodList WHERE date = :date")
    fun getDiaryFoodToDate(date: LocalDate): Flow<List<FoodEntity>>
}