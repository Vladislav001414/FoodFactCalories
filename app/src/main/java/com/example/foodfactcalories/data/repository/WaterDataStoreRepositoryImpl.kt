package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.datastore.WaterDetailsDataStore
import com.example.foodfactcalories.data.mappers.toPersonalDomain
import com.example.foodfactcalories.data.mappers.toWaterDetailsPrefs
import com.example.foodfactcalories.data.mappers.toWaterDomain
import com.example.foodfactcalories.domain.model.WaterDetails
import com.example.foodfactcalories.domain.repository.WaterDataStoreRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class WaterDataStoreRepositoryImpl @Inject constructor(
    val waterDataStore: WaterDetailsDataStore,
): WaterDataStoreRepository {
    override suspend fun saveWaterDetails(waterDetails: WaterDetails) {
        val waterDetailsPrefs = waterDetails.toWaterDetailsPrefs()
        waterDataStore.saveTargets(waterDetailsPrefs)
    }

    override fun observeWaterDetails(): Flow<WaterDetails> {
        return waterDataStore.targetsFlow.toWaterDomain()
    }
}