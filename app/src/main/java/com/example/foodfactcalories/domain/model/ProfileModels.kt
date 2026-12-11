package com.example.foodfactcalories.domain.model

enum class ActivityOption(val key: String) {
    SEDENTARY("Sedentary"),
    LIGHTLY_ACTIVE("Lightly active"),
    MODERATELY_ACTIVE("Moderately active"),
    VERY_ACTIVE("Very active");

    companion object {
        // Возвращает дефолтное значение, если ключ не найден или пришел null
        fun fromKey(key: String?): ActivityOption {
            return entries.firstOrNull { it.key == key } ?: LIGHTLY_ACTIVE
        }
    }
}

enum class GoalOption(val key: String) {
    LOSE_WEIGHT("Lose weight"),
    MAINTAIN_WEIGHT("Maintain weight"),
    GAIN_WEIGHT("Gain weight");

    companion object {
        fun fromKey(key: String?): GoalOption {
            return entries.firstOrNull { it.key == key } ?: MAINTAIN_WEIGHT
        }
    }
}

enum class WaterReminderInterval(val minutes: Int) {
    EVERY_1H(60),
    EVERY_1_5H(90),
    EVERY_2H(120),
    EVERY_3H(180);

    companion object {
        fun fromMinutes(minutes: Int?): WaterReminderInterval {
            return entries.firstOrNull { it.minutes == minutes } ?: EVERY_2H
        }
    }
}