package com.example.foodfactcalories.domain.model

import androidx.annotation.StringRes
import com.example.foodfactcalories.R

enum class UnitSystem(@StringRes val resId: Int) {
    METRIC(R.string.units_metric_short),
    IMPERIAL(R.string.units_imperial_short)
}

