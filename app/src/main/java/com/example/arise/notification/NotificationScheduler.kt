package com.example.arise.notification

import android.content.Context
import androidx.work.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

object NotificationScheduler {

    fun scheduleDailyReminder(context: Context, hour: Int = 19, minute: Int = 0) {
        val currentDate = Calendar.getInstance()
        val targetDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }

        if (targetDate.before(currentDate)) {
            targetDate.add(Calendar.DAY_OF_YEAR, 1)
        }

        val initialDelay = targetDate.timeInMillis - currentDate.timeInMillis

        val request = PeriodicWorkRequestBuilder<QuestReminderWorker>(
            24, TimeUnit.HOURS
        )
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "arise_daily_reminder",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}