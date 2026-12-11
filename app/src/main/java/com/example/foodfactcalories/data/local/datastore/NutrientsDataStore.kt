package com.example.foodfactcalories.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// 1. Data-модель уровня хранилища (заменяет Domain-модель внутри data/local)
data class NutrientTargetsPrefs(
    val kcal: Int?,
    val protein: Int?,
    val fat: Int?,
    val carbohydrates: Int?
)

// 2. В конструктор передаем DataStore<Preferences>, а не Context!
class NutrientsDataStore(
    private val dataStore: DataStore<Preferences>
) {

    private companion object {
        val KEY_KCAL = intPreferencesKey("target_kcal")
        val KEY_PROTEIN = intPreferencesKey("target_protein")
        val KEY_FAT = intPreferencesKey("target_fat")
        val KEY_CARBS = intPreferencesKey("target_carbs")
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
            // 3. Никаких дефолтных значений (2000.0) здесь — отдаем как есть (может быть null)
            NutrientTargetsPrefs(
                kcal = preferences[KEY_KCAL],
                protein = preferences[KEY_PROTEIN],
                fat = preferences[KEY_FAT],
                carbohydrates = preferences[KEY_CARBS]
            )
        }

    suspend fun saveTargets(prefs: NutrientTargetsPrefs) {
        dataStore.edit { preferences ->
            // Сохраняем только не-null значения (или перезаписываем)
            prefs.kcal?.let { preferences[KEY_KCAL] = it }
            prefs.protein?.let { preferences[KEY_PROTEIN] = it }
            prefs.fat?.let { preferences[KEY_FAT] = it }
            prefs.carbohydrates?.let { preferences[KEY_CARBS] = it }
        }
    }
}
