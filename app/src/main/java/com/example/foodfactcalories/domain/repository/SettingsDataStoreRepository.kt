package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.Settings
import com.example.foodfactcalories.domain.model.SettingsType
import com.example.foodfactcalories.domain.model.UnitSystem
import kotlinx.coroutines.flow.Flow

interface SettingsDataStoreRepository {

    suspend fun saveSettings(settingsType: SettingsType)

    fun getUnit(): Flow<UnitSystem>
    fun getSettings(): Flow<Settings>

}