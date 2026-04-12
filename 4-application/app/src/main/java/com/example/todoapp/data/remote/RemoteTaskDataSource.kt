package com.example.todoapp.data.remote

import com.example.todoapp.data.Todo

/**
 * Contract for a remote data source that mirrors the local task store.
 *
 * The repository calls into this **after** writing to Room (offline-first),
 * so network failures never block local operations.  Implementations can
 * target Firebase Firestore, a REST API, or any other backend.
 */
interface RemoteTaskDataSource {

    /** Push a single task to the remote store (upsert semantics). */
    suspend fun pushTask(todo: Todo)

    /** Bulk-push all local tasks (used during initial sync). */
    suspend fun pushAllTasks(todos: List<Todo>)

    /** Remove a task from the remote store. */
    suspend fun deleteTask(todoId: Int)

    /** Fetch all tasks currently stored remotely. */
    suspend fun fetchAllTasks(): List<Todo>
}
