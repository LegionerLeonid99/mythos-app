package com.example.todoapp.repository

import com.example.todoapp.data.Todo
import com.example.todoapp.data.TodoDao
import com.example.todoapp.data.remote.RemoteTaskDataSource
import com.example.todoapp.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

/**
 * Single source of truth — wraps the local [TodoDao] and optionally
 * pushes changes to a [RemoteTaskDataSource] (Firebase / REST API).
 *
 * Offline-first: local writes always succeed; remote writes are
 * best-effort and silently swallowed on failure so the user is
 * never blocked by network issues.
 */
class TodoRepository(
    private val todoDao: TodoDao,
    private val remoteDataSource: RemoteTaskDataSource? = null
) : TaskRepository {

    /** Live stream of all todos from the database. */
    override fun getAllTasks(): Flow<List<Todo>> = todoDao.getAllTodos()

    override suspend fun getTaskById(id: Int): Todo? = todoDao.getTodoById(id)

    override suspend fun insert(todo: Todo) {
        todoDao.insertTodo(todo)
        tryRemote { remoteDataSource?.pushTask(todo) }
    }

    override suspend fun update(todo: Todo) {
        todoDao.updateTodo(todo)
        tryRemote { remoteDataSource?.pushTask(todo) }
    }

    override suspend fun delete(todo: Todo) {
        todoDao.deleteTodo(todo)
        tryRemote { remoteDataSource?.deleteTask(todo.id) }
    }

    /**
     * Swallow remote errors — the local DB is the source of truth.
     * In production you'd log this or queue for retry.
     */
    private suspend fun tryRemote(block: suspend () -> Unit) {
        try {
            block()
        } catch (_: Exception) {
            // Remote sync failed — local write already succeeded
        }
    }
}
