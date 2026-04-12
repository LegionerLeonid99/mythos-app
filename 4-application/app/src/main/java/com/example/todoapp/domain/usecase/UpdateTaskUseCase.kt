package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import com.example.todoapp.domain.repository.TaskRepository

/**
 * Updates an existing task in the repository.
 * Used for category/priority changes, tag edits, and undo operations
 * where a full entity replacement is needed.
 */
class UpdateTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(todo: Todo) = repository.update(todo)
}
