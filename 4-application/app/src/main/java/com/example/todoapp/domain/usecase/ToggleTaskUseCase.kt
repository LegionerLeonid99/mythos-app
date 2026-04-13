package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import com.example.todoapp.domain.repository.TaskRepository

/**
 * Flips the completion state of a task and persists the change.
 *
 * Returns the *updated* [Todo] so the caller can track
 * what was changed (useful for undo support).
 */
class ToggleTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(todo: Todo): Todo {
        val isNowCompleted = !todo.isCompleted
        val updated = todo.copy(
            isCompleted = isNowCompleted,
            completedAt = if (isNowCompleted) System.currentTimeMillis() else null
        )
        repository.update(updated)
        return updated
    }
}
