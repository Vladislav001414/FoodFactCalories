package com.example.foodfactcalories.domain.model

import androidx.annotation.StringRes
import com.example.foodfactcalories.R

enum class AppLanguage(
    val code: String,
    @StringRes val titleResId: Int
) {
    SYSTEM("", R.string.language_system),
    ENGLISH("en", R.string.language_en),
    RUSSIAN("ru", R.string.language_ru),
    SPANISH("es", R.string.language_es),
    GERMAN("de", R.string.language_de),
    FRENCH("fr", R.string.language_fr),
    POLISH("pl", R.string.language_pl),
    UKRAINIAN("uk", R.string.language_uk),
    PORTUGUESE("pt", R.string.language_pt),
    ITALIAN("it", R.string.language_it),
    CHINESE("zh", R.string.language_zh),
    JAPANESE("ja", R.string.language_ja),
    KOREAN("ko", R.string.language_ko),
    ARABIC("ar", R.string.language_ar),
    HINDI("hi", R.string.language_hi),
    TURKISH("tr", R.string.language_tr);

    companion object {
        val all: List<AppLanguage> = entries

        fun fromCode(code: String?): AppLanguage {
            return entries.find { it.code == code } ?: SYSTEM
        }
    }
}

