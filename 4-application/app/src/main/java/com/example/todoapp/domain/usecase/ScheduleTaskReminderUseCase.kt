package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import com.example.todoapp.data.notification.ReminderScheduler

/**
 * Schedules or cancels a reminder notification for a task.
 *
 * The scheduling decision (should we schedule?) is business logic and
 * lives here; the *how* (WorkManager vs AlarmManager) is delegated to
 * the [ReminderScheduler] implementation in the data layer.
 */
class ScheduleTaskReminderUseCase(private val reminderScheduler: ReminderScheduler) {

    /** Schedule a reminder only if the task has a future due date and is not completed. */
    operator fun invoke(todo: Todo) {
        if (todo.dueDate != null && todo.dueDate > System.currentTimeMillis() && !todo.isCompleted) {
            reminderScheduler.schedule(todo)
        }
    }

    /** Cancel any pending reminder for the given task. */
    fun cancel(todoId: Int) {
        reminderScheduler.cancel(todoId)
    }
}
