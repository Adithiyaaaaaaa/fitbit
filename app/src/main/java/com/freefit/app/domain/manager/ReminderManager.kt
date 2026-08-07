package com.freefit.app.domain.manager

import android.content.Context
import androidx.work.*
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val workManager = WorkManager.getInstance(context)

    fun scheduleWaterReminder() {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(2, TimeUnit.HOURS)
            .setInputData(workDataOf("type" to "water"))
            .build()
        workManager.enqueueUniquePeriodicWork("water_reminder", ExistingPeriodicWorkPolicy.KEEP, request)
    }

    fun scheduleMealReminder() {
        // Example: logic to schedule around meal times
    }
}

class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val type = inputData.getString("type")
        val title = when(type) {
            "water" -> "Stay Hydrated!"
            "meal" -> "Time for your next meal"
            else -> "Reminder"
        }
        val message = "Open FreeFit to log your progress."
        
        // Show local notification logic here (omitted for brevity, can call a notification helper)
        return Result.success()
    }
}
