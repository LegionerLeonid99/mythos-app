package com.example.todoapp.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.todoapp.R

/**
 * WorkManager [Worker] that fires a local notification when a task's
 * due date/time is approaching.
 *
 * Receives task metadata via [inputData] and displays a high-priority
 * notification that includes the formatted due date and time.
 */
class TaskReminderWorker(
    private val context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val taskTitle = inputData.getString(KEY_TASK_TITLE) ?: return Result.failure()
        val taskId = inputData.getInt(KEY_TASK_ID, -1)
        val dueTime = inputData.getString(KEY_DUE_TIME) ?: ""

        createNotificationChannel()
        showNotification(taskId, taskTitle, dueTime)

        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Task Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for upcoming task due dates"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(taskId: Int, taskTitle: String, dueTime: String) {
        val contentText = if (dueTime.isNotEmpty())
            "\"$taskTitle\" is due $dueTime"
        else
            "\"$taskTitle\" is due soon!"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Task Reminder")
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(taskId, notification)
    }

    companion object {
        const val CHANNEL_ID = "task_reminders"
        const val KEY_TASK_TITLE = "task_title"
        const val KEY_TASK_ID = "task_id"
        const val KEY_DUE_TIME = "due_time"
    }
}
