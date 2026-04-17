package com.example.todoapp.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.todoapp.R
import com.example.todoapp.viewmodel.PomodoroPhase

/**
 * Helper to show Pomodoro-related notifications.
 */
class PomodoroNotificationManager(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pomodoro Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for Pomodoro timer phase completions"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showPhaseCompleteNotification(completedPhase: PomodoroPhase, nextPhase: PomodoroPhase) {
        val title = when (completedPhase) {
            PomodoroPhase.WORK -> "Focus Session Complete!"
            PomodoroPhase.SHORT_BREAK -> "Break Over!"
            PomodoroPhase.LONG_BREAK -> "Long Break Over!"
        }

        val content = when (nextPhase) {
            PomodoroPhase.WORK -> "Ready to start focusing?"
            PomodoroPhase.SHORT_BREAK -> "Take a short 5-minute break."
            PomodoroPhase.LONG_BREAK -> "Well done! Take a longer 15-minute break."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val CHANNEL_ID = "pomodoro_alerts"
        private const val NOTIFICATION_ID = 1002
    }
}
