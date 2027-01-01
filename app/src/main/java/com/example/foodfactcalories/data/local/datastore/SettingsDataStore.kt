package com.example.foodfactcalories.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.foodfactcalories.domain.model.AppLanguage
import com.example.foodfactcalories.domain.model.SettingsType
import com.example.foodfactcalories.domain.model.UnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

data class SettingsPrefs(
    val isDarkTheme: String?,
    val units: String?,
    val language: String?,
)

class SettingsDataStore(
    private val dataStore: DataStore<Preferences>
) {

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")

        val KEY_UNITS = stringPreferencesKey("units")

        val KEY_LANGUAGE = stringPreferencesKey("language")
    }

    val unitFlow: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs -> prefs[KEY_UNITS] ?: UnitSystem.METRIC.name }
        .distinctUntilChanged()

    val targetsFlow: Flow<SettingsPrefs> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            SettingsPrefs(
                isDarkTheme = preferences[KEY_THEME_MODE],
                units = preferences[KEY_UNITS],
                language = preferences[KEY_LANGUAGE]
            )
        }

    suspend fun saveTargetSetting(settingsType: SettingsType) {
        dataStore.edit { preferences ->

            when(settingsType){
                is SettingsType.ThemeSettings -> {
                    settingsType.isDarkTheme.let { preferences[KEY_THEME_MODE] = it }
                }
                is SettingsType.UnitSettings -> {
                    settingsType.unitSystem.let { preferences[KEY_UNITS] = it }
                }
                is SettingsType.LanguageSettings -> {
                    settingsType.language.let { preferences[KEY_LANGUAGE] = it }
                }
            }
        }
    }
}