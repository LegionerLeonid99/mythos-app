package com.example.todoapp.domain.repository

import com.example.todoapp.data.Todo
import kotlinx.coroutines.flow.Flow

/**
 * Domain-layer repository contract.
 *
 * Use cases depend on this interface (not the concrete [TodoRepository]),
 * keeping the domain layer free of data-layer details and enabling easy
 * testing with fakes.
 */
interface TaskRepository {

    /** Reactive stream of all tasks — Room pushes updates automatically. */
    fun getAllTasks(): Flow<List<Todo>>

    /** Retrieve a single task by its primary key, or null if not found. */
    suspend fun getTaskById(id: Int): Todo?

    suspend fun insert(todo: Todo)

    suspend fun update(todo: Todo)

    suspend fun delete(todo: Todo)
}
