package com.example.foodfactcalories.domain.model

import androidx.annotation.StringRes
import com.example.foodfactcalories.R
import java.time.LocalTime

enum class MealType(
    @StringRes val titleRes: Int,
    val startHour: Int,
    val endHour: Int
) {
    BREAKFAST(R.string.breakfast, 5, 11),
    LUNCH(R.string.lunch, 11, 16),
    DINNER(R.string.dinner, 16, 21),
    SNACK(R.string.snacks, 21, 5);

    companion object {
        fun fromTime(time: LocalTime = LocalTime.now()): MealType {
            val hour = time.hour
            return when (hour) {
                in 5..10 -> BREAKFAST
                in 11..15 -> LUNCH
                in 16..20 -> DINNER
                else -> SNACK
            }
        }
    }
}

