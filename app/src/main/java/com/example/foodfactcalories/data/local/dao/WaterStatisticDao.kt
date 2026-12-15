package com.example.foodfactcalories.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.foodfactcalories.data.local.entities.WaterStatisticEntity
import com.example.foodfactcalories.domain.model.WaterStatistic
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate


@Dao
interface WaterStatisticDao {

    @Insert
    suspend fun addWaterStatisticDay(waterStatisticEntity: WaterStatisticEntity)

    @Query("SELECT * FROM waterstatistic WHERE date = :date LIMIT 1")
    fun observeWaterStatisticDay(date: LocalDate) : Flow<WaterStatisticEntity?>

    @Query("SELECT * FROM waterstatistic WHERE date = :date LIMIT 1")
    suspend fun getWaterStatistic(date: LocalDate): WaterStatisticEntity?
}