package com.example.foodfactcalories.domain.model

sealed interface ProfileSettingsItem {

    data class GoalSelected(val newGoal: String): ProfileSettingsItem

    data class ActivityLevelSelected(val newLevel: String): ProfileSettingsItem

    data class ReminderFrequencySelected(val newFrequency: Int): ProfileSettingsItem

    data class WaterReminderChanged(val waterReminder: Boolean): ProfileSettingsItem

}