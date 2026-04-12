package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import com.example.todoapp.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

/**
 * Retrieves the reactive stream of all tasks from the repository.
 * This is the primary data source for the ViewModel's combined UI state.
 */
class GetTasksUseCase(private val repository: TaskRepository) {
    operator fun invoke(): Flow<List<Todo>> = repository.getAllTasks()
}
