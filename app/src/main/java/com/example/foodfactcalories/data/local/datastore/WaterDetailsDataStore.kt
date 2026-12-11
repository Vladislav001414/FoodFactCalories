package com.example.foodfactcalories.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// 1. Data-модель уровня хранилища (заменяет Domain-модель внутри data/local)
data class WaterDetailsPrefs(
    val targetWater: Int?,
    val waterReminder: Boolean?,
    val reminderFrequency: Int?,
)

// 2. В конструктор передаем DataStore<Preferences>, а не Context!
class WaterDetailsDataStore(
    private val dataStore: DataStore<Preferences>
) {

    private companion object {
        val KEY_TARGET_WATER = intPreferencesKey("target_water")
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
            // 3. Никаких дефолтных значений (2000.0) здесь — отдаем как есть (может быть null)
            WaterDetailsPrefs(
                targetWater = preferences[KEY_TARGET_WATER],
                waterReminder = preferences[KEY_WATER_REMINDER],
                reminderFrequency = preferences[KEY_REMINDER_FREQUENCY]
            )
        }

    suspend fun saveTargets(prefs: WaterDetailsPrefs) {
        dataStore.edit { preferences ->
            // Сохраняем только не-null значения (или перезаписываем)
            prefs.targetWater?.let { preferences[KEY_TARGET_WATER] = it }
            prefs.waterReminder?.let { preferences[KEY_WATER_REMINDER] = it }
            prefs.reminderFrequency?.let { preferences[KEY_REMINDER_FREQUENCY] = it }
        }
    }
}
