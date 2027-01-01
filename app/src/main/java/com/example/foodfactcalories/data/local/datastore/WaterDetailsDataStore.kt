package com.example.foodfactcalories.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

data class WaterDetailsPrefs(
    val targetWater: Double?,
    val waterReminder: Boolean?,
    val reminderFrequency: Int?,
)

class WaterDetailsDataStore(
    private val dataStore: DataStore<Preferences>
) {

    private companion object {
        val KEY_TARGET_WATER = doublePreferencesKey("target_water")
        val KEY_WATER_REMINDER = booleanPreferencesKey("water_reminder")
        val KEY_REMINDER_FREQUENCY = intPreferencesKey("reminder_frequency")
    }

    val targetsFlow: Flow<WaterDetailsPrefs> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            WaterDetailsPrefs(
                targetWater = preferences[KEY_TARGET_WATER],
                waterReminder = preferences[KEY_WATER_REMINDER],
                reminderFrequency = preferences[KEY_REMINDER_FREQUENCY]
            )
        }

    suspend fun saveTargets(prefs: WaterDetailsPrefs) {
        dataStore.edit { preferences ->
            prefs.targetWater?.let { preferences[KEY_TARGET_WATER] = it }
            prefs.waterReminder?.let { preferences[KEY_WATER_REMINDER] = it }
            prefs.reminderFrequency?.let { preferences[KEY_REMINDER_FREQUENCY] = it }
        }
    }
}
