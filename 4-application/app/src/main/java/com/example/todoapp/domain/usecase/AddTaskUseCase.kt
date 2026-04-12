package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import com.example.todoapp.domain.repository.TaskRepository

/**
 * Adds a new task after validating the title.
 * Blank titles are silently rejected — the UI should also disable
 * the add button, but this provides a defensive second check.
 */
class AddTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(todo: Todo) {
        if (todo.title.isBlank()) return
        repository.insert(todo.copy(title = todo.title.trim()))
    }
}
