package com.student.healthvault.service

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object HydrationScheduler {

    fun scheduleReminder(context: Context, intervalHours: Long = 1) {
        val workRequest = PeriodicWorkRequestBuilder<HydrationReminderWorker>(
            intervalHours, TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            HydrationReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    fun cancelReminder(context: Context) {
        WorkManager.getInstance(context)
            .cancelUniqueWork(HydrationReminderWorker.WORK_NAME)
    }
}