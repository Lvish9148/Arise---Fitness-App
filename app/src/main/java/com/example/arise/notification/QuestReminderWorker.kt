package com.example.arise.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.arise.MainActivity
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import com.example.arise.data.AppDatabase
import com.example.arise.logic.DateUtil

class QuestReminderWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val dao = AppDatabase.getInstance(applicationContext).appDao()
        val today = DateUtil.today()
        val todayQuests = dao.getQuestsForDate(today)

        // Only notify if there are incomplete quests
        val allCompleted = todayQuests.isNotEmpty() && todayQuests.all { it.isCompleted }

        if (!allCompleted) {
            showNotification()
        }

        return Result.success()
    }

    private fun showNotification() {
        val context = applicationContext
        val channelId = "arise_quest_reminder"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Quest Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily reminders to complete your quests"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("[ SYSTEM ]")
            .setContentText("You did not Complete all your Task. failure to Completion will result in penalty.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(1001, notification)
    }
}