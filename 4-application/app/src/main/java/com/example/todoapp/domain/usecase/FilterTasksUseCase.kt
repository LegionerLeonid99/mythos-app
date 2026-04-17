package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import com.example.todoapp.domain.model.TaskFilter

/**
 * Pure function — filters a task list by completion status.
 *
 * No repository dependency because this operates on an in-memory list
 * already emitted by the database Flow. This keeps the logic testable
 * without any mocking.
 */
class FilterTasksUseCase {
    operator fun invoke(tasks: List<Todo>, filter: TaskFilter): List<Todo> =
        when (filter) {
            TaskFilter.ALL       -> tasks.filter { !it.isDeleted }
            TaskFilter.COMPLETED -> tasks.filter { it.isCompleted && !it.isDeleted }
            TaskFilter.PENDING   -> tasks.filter { !it.isCompleted && !it.isDeleted }
            TaskFilter.TRASH     -> tasks.filter { it.isDeleted }
        }
}
