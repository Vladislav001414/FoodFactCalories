package com.example.foodfactcalories.domain.model

import com.example.foodfactcalories.R
import androidx.annotation.StringRes

enum class ThemeMode(@StringRes val resId: Int) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark)
}
