package com.example.todoapp.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.todoapp.R

/**
 * Helper to show task completion and streak notifications.
 */
class TaskNotificationManager(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Task Completion",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for completing tasks and streaks"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showTaskCompletedNotification(title: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Task Completed!")
            .setContentText("Well done on finishing: $title")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(COMPLETION_ID, notification)
    }

    fun showStreakNotification(streakCount: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Awesome Streak!")
            .setContentText("You've completed tasks for $streakCount days in a row!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(STREAK_ID, notification)
    }

    companion object {
        private const val CHANNEL_ID = "task_completion_channel"
        private const val COMPLETION_ID = 2001
        private const val STREAK_ID = 2002
    }
}
