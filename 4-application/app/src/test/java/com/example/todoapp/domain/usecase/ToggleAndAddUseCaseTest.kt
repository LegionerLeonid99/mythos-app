package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import com.example.todoapp.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [ToggleTaskUseCase].
 * Uses a simple fake repository to verify toggle behavior.
 */
class ToggleTaskUseCaseTest {

    private lateinit var toggleTask: ToggleTaskUseCase
    private lateinit var fakeRepository: FakeTaskRepository

    @Before
    fun setup() {
        fakeRepository = FakeTaskRepository()
        toggleTask = ToggleTaskUseCase(fakeRepository)
    }

    @Test
    fun `toggling pending task marks it completed`() = runTest {
        val todo = Todo(id = 1, title = "Test", isCompleted = false)
        val result = toggleTask(todo)
        assertTrue(result.isCompleted)
    }

    @Test
    fun `toggling completed task marks it pending`() = runTest {
        val todo = Todo(id = 1, title = "Test", isCompleted = true)
        val result = toggleTask(todo)
        assertFalse(result.isCompleted)
    }

    @Test
    fun `toggle preserves other fields`() = runTest {
        val todo = Todo(
            id = 42, title = "Preserve me", isCompleted = false,
            category = "Work", priority = 3, tags = listOf("urgent"),
            dueDate = 1000L, createdAt = 500L
        )
        val result = toggleTask(todo)
        assertEquals(42, result.id)
        assertEquals("Preserve me", result.title)
        assertEquals("Work", result.category)
        assertEquals(3, result.priority)
        assertEquals(listOf("urgent"), result.tags)
        assertEquals(1000L, result.dueDate)
        assertEquals(500L, result.createdAt)
    }

    @Test
    fun `toggle persists updated todo to repository`() = runTest {
        val todo = Todo(id = 1, title = "Test", isCompleted = false)
        toggleTask(todo)
        val updated = fakeRepository.lastUpdatedTodo
        assertNotNull(updated)
        assertTrue(updated!!.isCompleted)
    }
}

/**
 * Unit tests for [AddTaskUseCase].
 */
class AddTaskUseCaseTest {

    private lateinit var addTask: AddTaskUseCase
    private lateinit var fakeRepository: FakeTaskRepository

    @Before
    fun setup() {
        fakeRepository = FakeTaskRepository()
        addTask = AddTaskUseCase(fakeRepository)
    }

    @Test
    fun `blank title is rejected`() = runTest {
        addTask(Todo(title = ""))
        assertNull(fakeRepository.lastInsertedTodo)
    }

    @Test
    fun `whitespace-only title is rejected`() = runTest {
        addTask(Todo(title = "   "))
        assertNull(fakeRepository.lastInsertedTodo)
    }

    @Test
    fun `valid title is trimmed and inserted`() = runTest {
        addTask(Todo(title = "  Hello World  "))
        assertEquals("Hello World", fakeRepository.lastInsertedTodo?.title)
    }

    @Test
    fun `task metadata is preserved on insert`() = runTest {
        val todo = Todo(
            title = "Test", category = "Work",
            priority = 2, tags = listOf("a", "b"), dueDate = 999L
        )
        addTask(todo)
        val inserted = fakeRepository.lastInsertedTodo!!
        assertEquals("Work", inserted.category)
        assertEquals(2, inserted.priority)
        assertEquals(listOf("a", "b"), inserted.tags)
        assertEquals(999L, inserted.dueDate)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Fake repository shared across test classes in this file
// ─────────────────────────────────────────────────────────────────────────────

private class FakeTaskRepository : TaskRepository {
    var lastInsertedTodo: Todo? = null
    var lastUpdatedTodo: Todo? = null
    var lastDeletedTodo: Todo? = null

    override fun getAllTasks(): Flow<List<Todo>> = flowOf(emptyList())
    override suspend fun getTaskById(id: Int): Todo? = null
    override suspend fun insert(todo: Todo) { lastInsertedTodo = todo }
    override suspend fun update(todo: Todo) { lastUpdatedTodo = todo }
    override suspend fun delete(todo: Todo) { lastDeletedTodo = todo }
}
