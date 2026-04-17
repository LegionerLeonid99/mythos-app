package com.example.todoapp.domain.model

/**
 * Sort orders available for the task list.
 * Actual sorting logic lives in [SortTasksUseCase].
 */
enum class TaskSortOrder(val displayName: String) {
    BY_CREATION_DATE("Creation Date"),
    BY_DUE_DATE("Due Date"),
    BY_COMPLETION_STATUS("Status"),
    BY_PRIORITY("Priority"),
    BY_TAG("Tag")
}
