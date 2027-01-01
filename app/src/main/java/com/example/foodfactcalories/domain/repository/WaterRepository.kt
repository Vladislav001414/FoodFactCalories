package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.WaterItem
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface WaterRepository {

    suspend fun addNewWaterVolume(volume: Double, date: LocalDate)

    suspend fun deleteWater(id: Int)

    suspend fun updateWater(id: Int, volume: Double)

    fun observeWaterItem(date: LocalDate): Flow<List<WaterItem>>
}