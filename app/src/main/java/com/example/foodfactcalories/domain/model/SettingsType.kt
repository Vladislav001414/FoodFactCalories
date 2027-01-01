package com.example.foodfactcalories.domain.model

sealed interface SettingsType {

    data class ThemeSettings(val isDarkTheme: String): SettingsType

    data class UnitSettings(val unitSystem: String): SettingsType

    data class LanguageSettings(val language: String): SettingsType
}