package com.example.foodfactcalories.data.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.foodfactcalories.domain.repository.WaterReminderRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import java.util.concurrent.TimeUnit

class WorkManagerWaterScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : WaterReminderRepository {

    companion object {
        private const val WORK_NAME = "water_reminder_work"
    }

    override fun scheduleReminder(intervalMinutes: Long) {
        val request = PeriodicWorkRequestBuilder<WaterReminderWorker>(
            repeatInterval = intervalMinutes,
            repeatIntervalTimeUnit = TimeUnit.MINUTES,
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    override fun cancelReminder() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
