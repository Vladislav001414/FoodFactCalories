package com.example.foodfactcalories.domain.model

import androidx.annotation.StringRes
import com.example.foodfactcalories.R

enum class ActivityOption(
    @StringRes val titleResId: Int
) {
    SEDENTARY(R.string.activity_sedentary),
    LIGHTLY_ACTIVE(R.string.activity_lightly_active),
    MODERATELY_ACTIVE(R.string.activity_moderately_active),
    VERY_ACTIVE(R.string.activity_very_active);

    companion object {
        fun fromKey(name: String?): ActivityOption {
            return entries.firstOrNull { it.name == name } ?: LIGHTLY_ACTIVE
        }
    }
}

enum class GoalOption(
    @StringRes val titleResId: Int
) {
    LOSE_WEIGHT(R.string.goal_lose_weight),
    MAINTAIN_WEIGHT(R.string.goal_maintain_weight),
    GAIN_WEIGHT(R.string.goal_gain_weight);

    companion object {
        fun fromKey(name: String?): GoalOption {
            return entries.firstOrNull { it.name == name } ?: MAINTAIN_WEIGHT
        }
    }
}

enum class WaterReminderInterval(
    val minutes: Int,
    @StringRes val titleResId: Int
) {
    EVERY_1H(60, R.string.water_interval_1h),
    EVERY_1_5H(90, R.string.water_interval_1_5h),
    EVERY_2H(120, R.string.water_interval_2h),
    EVERY_3H(180, R.string.water_interval_3h);

    companion object {
        fun fromMinutes(minutes: Int?): WaterReminderInterval {
            return entries.firstOrNull { it.minutes == minutes } ?: EVERY_2H
        }
    }
}
