package com.example.foodfactcalories.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.foodfactcalories.data.local.entities.ScannedFoodEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface ScannedFoodDao {

    @Insert
    suspend fun addScannedFood(entity: ScannedFoodEntity)

    @Query("SELECT * FROM scannedFoodList WHERE barcode = :barcode LIMIT 1")
    suspend fun getScannedFood(barcode: String): ScannedFoodEntity?

    @Query("SELECT * FROM scannedFoodList")
    fun observeScannedFoodList(): Flow<List<ScannedFoodEntity>>


}