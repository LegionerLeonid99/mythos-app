package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import com.example.todoapp.domain.repository.TaskRepository

/**
 * Permanently removes a task from the repository.
 * The caller (ViewModel) is responsible for holding a copy
 * for undo support before invoking this use case.
 */
class DeleteTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(todo: Todo) = repository.delete(todo)
}
