package com.example.todoapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Room Data Access Object — defines all database operations for [Todo].
 *
 * Returning a [Flow] from [getAllTodos] means Room will automatically push
 * a fresh list to collectors whenever the table changes.
 */
@Dao
interface TodoDao {

    /** Observe all todos, ordered newest-first. */
    @Query("SELECT * FROM todos ORDER BY createdAt DESC")
    fun getAllTodos(): Flow<List<Todo>>

    /** Retrieve a single todo by primary key (used for undo / sync). */
    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun getTodoById(id: Int): Todo?

    /** Insert a new todo. REPLACE strategy handles accidental duplicate IDs. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: Todo)

    /** Update an existing todo (e.g. toggle isCompleted). */
    @Update
    suspend fun updateTodo(todo: Todo)

    /** Permanently remove a todo. */
    @Delete
    suspend fun deleteTodo(todo: Todo)

    /** Get All todos. */
    @Query("SELECT * FROM todos WHERE isDeleted = 0")
    fun getAllTasks(): Flow<List<Todo>>

}
