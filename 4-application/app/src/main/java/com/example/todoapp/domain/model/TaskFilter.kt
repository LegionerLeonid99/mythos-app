package com.example.todoapp.domain.model

/**
 * Filters that the user can apply to the task list.
 * Business logic for each filter lives in [FilterTasksUseCase].
 */
enum class TaskFilter(val displayName: String) {
    ALL("All"),
    COMPLETED("Completed"),
    PENDING("Pending"),
    TRASH("Trash")
}
