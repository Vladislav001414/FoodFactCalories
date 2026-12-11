package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.WaterDetails
import kotlinx.coroutines.flow.Flow

interface WaterDataStoreRepository {

    suspend fun saveWaterDetails(waterDetails: WaterDetails)

    fun observeWaterDetails(): Flow<WaterDetails>

}