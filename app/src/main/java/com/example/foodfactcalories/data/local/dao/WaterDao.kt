package com.example.foodfactcalories.data.local.dao


import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Insert
import com.example.foodfactcalories.data.local.entities.WaterEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate


@Dao
interface WaterDao {

   @Insert
   suspend fun addWater(waterEntity: WaterEntity)

   @Query("DELETE FROM waterList WHERE id = :id")
   suspend fun deleteWater(id: Int)

   @Query("UPDATE waterList SET volume = :volume WHERE id = :id")
   suspend fun updateWater(id: Int, volume: Double)

   @Query("SELECT * FROM waterList WHERE date = :date ORDER BY time DESC")
   fun observeWaterData(date: LocalDate): Flow<List<WaterEntity>>

}