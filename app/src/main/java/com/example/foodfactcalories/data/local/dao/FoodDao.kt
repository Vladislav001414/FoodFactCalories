package com.example.foodfactcalories.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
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
    fun observeDiaryFoodToDate(date: LocalDate): Flow<List<FoodEntity>>
    @Query("SELECT * FROM foodList WHERE date = :date")
    suspend fun getDiaryFoodToDate(date: LocalDate): List<FoodEntity>

    @Query("SELECT * FROM foodList WHERE id = :id")
    suspend fun getSingleFoodItem(id: Int): FoodEntity

    @Query("UPDATE foodList SET weight = :weight, kcal = :kcal, protein = :protein, fat = :fat, carbohydrates = :carbohydrates WHERE id = :id")
    suspend fun updateDiaryFood(id: Int, weight: Int, kcal: Double, protein: Double, fat: Double, carbohydrates: Double )

    @Query("DELETE FROM foodList WHERE id = :id")
    suspend fun deleteFood(id: Int)

}