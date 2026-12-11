package com.example.foodfactcalories.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// 1. Data-модель уровня хранилища (заменяет Domain-модель внутри data/local)
data class PersonalDetailsPrefs(
    val height: Int?,
    val age: Int?,
    val currentWeight: Int?,
    val targetWeight: Int?,
    val goal: String?,
    val activityLevel: String?
)

// 2. В конструктор передаем DataStore<Preferences>, а не Context!
class PersonalDetailsDataStore(
    private val dataStore: DataStore<Preferences>
) {

    private companion object {
        val KEY_HEIGHT = intPreferencesKey("height")
        val KEY_AGE = intPreferencesKey("age")
        val KEY_CURRENT_WEIGHT = intPreferencesKey("current_weight")
        val KEY_TARGET_WEIGHT = intPreferencesKey("target_weight")
        val KEY_GOAL = stringPreferencesKey("goal")
        val KEY_ACTIVITY_LEVEL = stringPreferencesKey("activity_level")
    }

    val targetsFlow: Flow<PersonalDetailsPrefs> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            // 3. Никаких дефолтных значений (2000.0) здесь — отдаем как есть (может быть null)
            PersonalDetailsPrefs(
                height = preferences[KEY_HEIGHT],
                age = preferences[KEY_AGE],
                currentWeight = preferences[KEY_CURRENT_WEIGHT],
                targetWeight = preferences[KEY_TARGET_WEIGHT],
                goal = preferences[KEY_GOAL],
                activityLevel = preferences[KEY_ACTIVITY_LEVEL]
            )
        }

    suspend fun saveTargets(prefs: PersonalDetailsPrefs) {
        dataStore.edit { preferences ->
            // Сохраняем только не-null значения (или перезаписываем)
            prefs.height?.let { preferences[KEY_HEIGHT] = it }
            prefs.age?.let { preferences[KEY_AGE] = it }
            prefs.currentWeight?.let { preferences[KEY_CURRENT_WEIGHT] = it }
            prefs.targetWeight?.let { preferences[KEY_TARGET_WEIGHT] = it }
            prefs.goal?.let {  preferences[KEY_GOAL] = it }
            prefs.activityLevel?.let{ preferences[KEY_ACTIVITY_LEVEL] = it }
        }
    }
}
