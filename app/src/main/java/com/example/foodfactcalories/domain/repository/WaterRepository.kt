package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.WaterItem
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface WaterRepository {

    suspend fun addNewWaterVolume(volume: Int, date: LocalDate)

    suspend fun deleteWater(id: Int)

    fun observeWaterItem(date: LocalDate): Flow<List<WaterItem>>
}