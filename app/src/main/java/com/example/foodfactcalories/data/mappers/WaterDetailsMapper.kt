package com.example.foodfactcalories.data.mappers

import com.example.foodfactcalories.data.local.datastore.WaterDetailsPrefs
import com.example.foodfactcalories.domain.model.WaterDetails
import com.example.foodfactcalories.domain.model.WaterStatistic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

fun WaterDetails.toWaterDetailsPrefs(): WaterDetailsPrefs {
    val waterDetailsPrefs = WaterDetailsPrefs(
        targetWater = this.targetWater,
        waterReminder = this.waterReminder,
        reminderFrequency = this.reminderFrequency
    )

    return waterDetailsPrefs
}

fun Flow<WaterDetailsPrefs>.toWaterDomain(): Flow<WaterDetails>{

    val waterDetails = this.map { item ->
        WaterDetails(
            targetWater = item.targetWater ?: 2000.0,
            waterReminder = item.waterReminder ?: false,
            reminderFrequency = item.reminderFrequency ?: 120
        )
    }
    return waterDetails
}
