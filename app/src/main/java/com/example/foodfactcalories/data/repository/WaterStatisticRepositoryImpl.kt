package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.dao.WaterDao
import com.example.foodfactcalories.data.local.dao.WaterStatisticDao
import com.example.foodfactcalories.data.local.datastore.SettingsDataStore
import com.example.foodfactcalories.data.local.datastore.WaterDetailsDataStore
import com.example.foodfactcalories.data.local.entities.WaterStatisticEntity
import com.example.foodfactcalories.data.mappers.toEnumOrDefault
import com.example.foodfactcalories.domain.model.UnitSystem
import com.example.foodfactcalories.domain.model.WaterStatistic
import com.example.foodfactcalories.domain.repository.WaterStatisticRepository
import com.example.foodfactcalories.presentation.util.roundTo
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import java.time.LocalDate

class WaterStatisticRepositoryImpl @Inject constructor(
    private val waterStatisticDao: WaterStatisticDao,
    private val waterDao: WaterDao,
    private val waterDataStore: WaterDetailsDataStore,
    private val settingsDataStore: SettingsDataStore
): WaterStatisticRepository {

    override fun observeStatisticDay(date: LocalDate): Flow<WaterStatistic> {
        val observeWaterStatistic = waterStatisticDao.observeWaterStatisticDay(date)
            .onStart {
                ensureStatisticExists(date)
            }
            .filterNotNull()
        return combine(
            waterDao.observeWaterData(date),
            observeWaterStatistic,
            settingsDataStore.unitFlow,
        ) { waterList, targetsEntity, unit ->
            val intakeCount = waterList.size
            val consumedMl = waterList.sumOf { it.volume }
            val glassesIntake = (consumedMl / 250.0).roundTo(1)
            val avgIntake = if (intakeCount > 0) (consumedMl / intakeCount).roundTo(1) else 0.0
            WaterStatistic(
                id = targetsEntity.id,
                date = date,
                currentWater = waterList.sumOf { it.volume },
                targetWater = targetsEntity.targetWater,
                intakeCount = intakeCount,
                glassesIntake = glassesIntake,
                avgIntake = avgIntake,
                unit = unit.toEnumOrDefault(UnitSystem.METRIC)
            )
        }
    }

    private suspend fun ensureStatisticExists(date: LocalDate) {
        val existing = waterStatisticDao.getWaterStatistic(date)
        if (existing == null) {
            val currentWaterTarget = waterDataStore.targetsFlow.first().targetWater ?: 2000.0

            waterStatisticDao.addWaterStatisticDay(
                WaterStatisticEntity(
                    date = date,
                    targetWater = currentWaterTarget
                )
            )
        }
    }
}