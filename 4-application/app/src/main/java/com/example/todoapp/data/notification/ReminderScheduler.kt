package com.example.todoapp.data.notification

import com.example.todoapp.data.Todo

/**
 * Abstraction for scheduling / cancelling task reminders.
 *
 * The domain layer depends on this interface; the concrete implementation
 * ([WorkManagerReminderScheduler]) lives in the data layer and uses
 * Android-specific APIs that should not leak into business logic.
 */
interface ReminderScheduler {

    /** Schedule a notification for [todo] based on its due date. */
    fun schedule(todo: Todo)

    /** Cancel any pending notification for the given task. */
    fun cancel(todoId: Int)
}
