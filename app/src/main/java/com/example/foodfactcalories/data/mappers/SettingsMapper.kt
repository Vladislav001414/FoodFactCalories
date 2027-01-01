package com.example.foodfactcalories.data.mappers

import com.example.foodfactcalories.data.local.datastore.SettingsPrefs
import com.example.foodfactcalories.domain.model.AppLanguage
import com.example.foodfactcalories.domain.model.Settings
import com.example.foodfactcalories.domain.model.ThemeMode
import com.example.foodfactcalories.domain.model.UnitSystem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


fun Flow<SettingsPrefs>.toSettingsDomain(): Flow<Settings>{
    return this.map { item->
        Settings(
            themeMode = item.isDarkTheme.toEnumOrDefault(ThemeMode.SYSTEM),
            units = item.units.toEnumOrDefault(UnitSystem.METRIC),
            language = AppLanguage.fromCode(item.language)
        )
    }
}


inline fun <reified T : Enum<T>> String?.toEnumOrDefault(default: T): T {
    return enumValues<T>().find { it.name == this } ?: default
}
