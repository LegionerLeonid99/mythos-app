package com.example.todoapp.repository

import com.example.todoapp.data.Todo
import com.example.todoapp.data.TodoDao
import com.example.todoapp.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth — wraps the local [TodoDao].
 *
 * Offline-first: local writes always succeed; remote writes are
 * best-effort and silently swallowed on failure so the user is
 * never blocked by network issues.
 */
class TodoRepository(
    private val todoDao: TodoDao,
) : TaskRepository {

    /** Live stream of all todos from the database. */
    override fun getAllTasks(): Flow<List<Todo>> = todoDao.getAllTodos()

    override suspend fun getTaskById(id: Int): Todo? = todoDao.getTodoById(id)

    override suspend fun insert(todo: Todo) {
        todoDao.insertTodo(todo)
    }

    override suspend fun update(todo: Todo) {
        todoDao.updateTodo(todo)
    }

    override suspend fun delete(todo: Todo) {
        todoDao.deleteTodo(todo)
    }

    /**
     * Swallow remote errors — the local DB is the source of truth.
     * Suspended
     */
    private suspend fun tryRemote(block: suspend () -> Unit) {
        try {
            block()
        } catch (_: Exception) {
            // Remote sync failed — local write already succeeded
        }
    }
}

