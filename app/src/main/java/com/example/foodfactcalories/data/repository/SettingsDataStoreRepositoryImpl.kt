package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.datastore.SettingsDataStore
import com.example.foodfactcalories.data.mappers.toEnumOrDefault
import com.example.foodfactcalories.data.mappers.toSettingsDomain
import com.example.foodfactcalories.domain.model.Settings
import com.example.foodfactcalories.domain.model.SettingsType
import com.example.foodfactcalories.domain.model.UnitSystem
import com.example.foodfactcalories.domain.repository.SettingsDataStoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsDataStoreRepositoryImpl
@Inject constructor(
    private val settingsDataStore: SettingsDataStore
): SettingsDataStoreRepository  {
    override suspend fun saveSettings(settingsType: SettingsType) {
        settingsDataStore.saveTargetSetting(settingsType)
    }

    override fun getUnit(): Flow<UnitSystem> {
        return settingsDataStore.unitFlow.map { unit ->
            unit.toEnumOrDefault(UnitSystem.METRIC)
        }
    }

    override fun getSettings(): Flow<Settings> {
        return settingsDataStore.targetsFlow.toSettingsDomain()
    }


}