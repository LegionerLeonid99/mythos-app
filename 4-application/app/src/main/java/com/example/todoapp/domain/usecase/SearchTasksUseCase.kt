package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo

/**
 * Pure function — filters tasks whose title, category, or tags
 * contain the search query (case-insensitive).
 *
 * Returns the full list when the query is blank so callers do not
 * need a separate "no-search" code path.
 */
class SearchTasksUseCase {
    operator fun invoke(tasks: List<Todo>, query: String): List<Todo> {
        if (query.isBlank()) return tasks
        val normalised = query.trim().lowercase()
        return tasks.filter { todo ->
            todo.title.lowercase().contains(normalised) ||
            todo.category.lowercase().contains(normalised) ||
            todo.tags.any { it.lowercase() == normalised } ||
            todo.tags.any { it.lowercase().contains(normalised) }
        }
    }
}
