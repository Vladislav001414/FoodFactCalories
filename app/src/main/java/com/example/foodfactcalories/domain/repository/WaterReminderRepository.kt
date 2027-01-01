package com.example.foodfactcalories.domain.repository

interface WaterReminderRepository {

    fun scheduleReminder(intervalMinutes: Long)

    fun cancelReminder()
}
