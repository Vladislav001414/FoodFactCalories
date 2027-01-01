package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.dao.WaterDao
import com.example.foodfactcalories.data.local.entities.WaterEntity
import com.example.foodfactcalories.data.mappers.toWaterItemList
import com.example.foodfactcalories.domain.model.WaterItem
import com.example.foodfactcalories.domain.repository.WaterRepository
import com.example.foodfactcalories.domain.util.TimeProvider
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate


class WaterRepositoryImpl @Inject constructor(
    private val waterDao: WaterDao,
    private val timeProvider: TimeProvider
): WaterRepository {
    override suspend fun addNewWaterVolume(volume: Double, date: LocalDate) {
        val item = WaterEntity(
            date = date,
            time = timeProvider.currentTime(),
            volume = volume
        )
        waterDao.addWater(item)
    }

    override suspend fun deleteWater(id: Int) {
        waterDao.deleteWater(id)
    }

    override suspend fun updateWater(id: Int, volume: Double) {
        waterDao.updateWater(id = id, volume = volume)
    }

    override fun observeWaterItem(date: LocalDate): Flow<List<WaterItem>> {
        return waterDao.observeWaterData(date = date).map { item ->
            item.toWaterItemList()
        }
    }
}