package com.example.foodfactcalories.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException


data class NutrientTargetsPrefs(
    val kcal: Int?,
    val protein: Double?,
    val fat: Double?,
    val carbohydrates: Double?
)

class NutrientsDataStore(
    private val dataStore: DataStore<Preferences>
) {

    private companion object {
        val KEY_KCAL = intPreferencesKey("target_kcal")
        val KEY_PROTEIN = doublePreferencesKey("target_protein")
        val KEY_FAT = doublePreferencesKey("target_fat")
        val KEY_CARBS = doublePreferencesKey("target_carbs")
    }

    val targetsFlow: Flow<NutrientTargetsPrefs> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            NutrientTargetsPrefs(
                kcal = preferences[KEY_KCAL],
                protein = preferences[KEY_PROTEIN],
                fat = preferences[KEY_FAT],
                carbohydrates = preferences[KEY_CARBS]
            )
        }

    suspend fun saveTargets(prefs: NutrientTargetsPrefs) {
        dataStore.edit { preferences ->
            prefs.kcal?.let { preferences[KEY_KCAL] = it }
            prefs.protein?.let { preferences[KEY_PROTEIN] = it }
            prefs.fat?.let { preferences[KEY_FAT] = it }
            prefs.carbohydrates?.let { preferences[KEY_CARBS] = it }
        }
    }
}
