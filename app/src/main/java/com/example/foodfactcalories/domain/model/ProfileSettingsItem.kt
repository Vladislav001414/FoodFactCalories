package com.example.foodfactcalories.domain.model

sealed interface ProfileSettingsItem {

    data class GoalSelected(val newGoal: GoalOption): ProfileSettingsItem

    data class ActivityLevelSelected(val newLevel: ActivityOption): ProfileSettingsItem

    data class ReminderFrequencySelected(val newFrequency: Int): ProfileSettingsItem

    data class WaterReminderChanged(val waterReminder: Boolean): ProfileSettingsItem

}