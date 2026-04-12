package com.example.todoapp.data.notification

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.todoapp.data.Todo
import java.util.concurrent.TimeUnit

/**
 * [ReminderScheduler] backed by WorkManager.
 *
 * Each task gets a *unique* work name so scheduling the same task twice
 * replaces the old reminder (REPLACE policy) rather than duplicating it.
 * Reminder fires 30 minutes before the due date by default.
 */
class WorkManagerReminderScheduler(
    private val context: Context
) : ReminderScheduler {

    override fun schedule(todo: Todo) {
        val dueDate = todo.dueDate ?: return
        val delay = dueDate - System.currentTimeMillis() - REMINDER_OFFSET_MS

        // If the due date has already passed (or is within the offset), skip
        if (delay <= 0) return

        val inputData = Data.Builder()
            .putInt(TaskReminderWorker.KEY_TASK_ID, todo.id)
            .putString(TaskReminderWorker.KEY_TASK_TITLE, todo.title)
            .build()

        val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .addTag(getTagForTask(todo.id))
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                getUniqueWorkName(todo.id),
                ExistingWorkPolicy.REPLACE,
                request
            )
    }

    override fun cancel(todoId: Int) {
        WorkManager.getInstance(context)
            .cancelUniqueWork(getUniqueWorkName(todoId))
    }

    private fun getUniqueWorkName(todoId: Int) = "task_reminder_$todoId"
    private fun getTagForTask(todoId: Int) = "task_$todoId"

    companion object {
        /** Remind 30 minutes before due date. */
        private const val REMINDER_OFFSET_MS = 30 * 60 * 1000L
    }
}
