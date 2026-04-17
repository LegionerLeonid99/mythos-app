package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import com.example.todoapp.domain.model.TaskSortOrder

/**
 * Pure function — sorts a task list by the chosen [TaskSortOrder].
 *
 * Sorting is done in-memory on an already-filtered list so the
 * database query stays simple (always ORDER BY createdAt DESC).
 */
class SortTasksUseCase {
    operator fun invoke(tasks: List<Todo>, sortOrder: TaskSortOrder): List<Todo> =
        when (sortOrder) {
            TaskSortOrder.BY_CREATION_DATE ->
                tasks.sortedByDescending { it.createdAt }

            TaskSortOrder.BY_DUE_DATE ->
                // Tasks without a due date sink to the bottom
                tasks.sortedWith(compareBy(nullsLast()) { it.dueDate })

            TaskSortOrder.BY_COMPLETION_STATUS ->
                // Pending tasks first, then completed
                tasks.sortedBy { it.isCompleted }

            TaskSortOrder.BY_PRIORITY ->
                // Highest priority first
                tasks.sortedByDescending { it.priority }

            TaskSortOrder.BY_TAG ->
                // Sort by first tag alphabetical, tasks without tags at the bottom
                tasks.sortedWith(compareBy(nullsLast()) { it.tags.firstOrNull() })
        }
}
