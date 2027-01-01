package com.example.foodfactcalories.domain.model

data class Settings(
    val themeMode: ThemeMode,
    val units: UnitSystem,
    val language: AppLanguage
)
