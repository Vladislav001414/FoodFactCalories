package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.dao.WaterDao
import com.example.foodfactcalories.data.local.dao.WaterStatisticDao
import com.example.foodfactcalories.data.local.datastore.WaterDetailsDataStore
import com.example.foodfactcalories.data.local.entities.NutrientStatisticEntity
import com.example.foodfactcalories.data.local.entities.WaterStatisticEntity
import com.example.foodfactcalories.data.mappers.toTargetsDomain
import com.example.foodfactcalories.domain.model.NutrientStatistic
import com.example.foodfactcalories.domain.model.WaterStatistic
import com.example.foodfactcalories.domain.repository.WaterDataStoreRepository
import com.example.foodfactcalories.domain.repository.WaterStatisticRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import java.time.LocalDate
import kotlin.math.roundToInt

class WaterStatisticRepositoryImpl @Inject constructor(
    private val waterStatisticDao: WaterStatisticDao,
    private val waterDao: WaterDao,
    private val waterDataStore: WaterDetailsDataStore
): WaterStatisticRepository {

    override fun observeStatisticDay(date: LocalDate): Flow<WaterStatistic> {
        val observeWaterStatistic = waterStatisticDao.observeWaterStatisticDay(date)
            .onStart {
                // Выполняется один раз при подписке перед тем, как отдать данные в UI
                ensureStatisticExists(date)
            }
            .filterNotNull()
        return combine(
            waterDao.observeWaterData(date),      // Поток списка еды за день
            observeWaterStatistic   // Поток целей за день (создается при старте)
        ) { waterList, targetsEntity ->
            WaterStatistic(
                id = targetsEntity.id,
                date = date,
                currentWater = waterList.sumOf { it.volume },
                targetWater = targetsEntity.targetWater
            )
        }
    }

    private suspend fun ensureStatisticExists(date: LocalDate) {
        val existing = waterStatisticDao.getWaterStatistic(date)
        if (existing == null) {
            // Достаем актуальные цели из DataStore и маппим с дефолтами
            val currentWaterTarget = waterDataStore.targetsFlow.first().targetWater ?: 2000

            waterStatisticDao.addWaterStatisticDay(
                WaterStatisticEntity(
                    date = date,
                    targetWater = currentWaterTarget
                )
            )
        }
    }
}