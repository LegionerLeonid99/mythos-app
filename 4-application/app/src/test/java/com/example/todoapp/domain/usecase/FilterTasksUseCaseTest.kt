package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import com.example.todoapp.domain.model.TaskFilter
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [FilterTasksUseCase].
 * Pure function — no mocks needed.
 */
class FilterTasksUseCaseTest {

    private lateinit var filterTasks: FilterTasksUseCase
    private lateinit var sampleTasks: List<Todo>

    @Before
    fun setup() {
        filterTasks = FilterTasksUseCase()
        sampleTasks = listOf(
            Todo(id = 1, title = "Task A", isCompleted = false),
            Todo(id = 2, title = "Task B", isCompleted = true),
            Todo(id = 3, title = "Task C", isCompleted = false),
            Todo(id = 4, title = "Task D", isCompleted = true),
            Todo(id = 5, title = "Task E", isCompleted = false)
        )
    }

    @Test
    fun `ALL filter returns all tasks`() {
        val result = filterTasks(sampleTasks, TaskFilter.ALL)
        assertEquals(5, result.size)
        assertEquals(sampleTasks, result)
    }

    @Test
    fun `COMPLETED filter returns only completed tasks`() {
        val result = filterTasks(sampleTasks, TaskFilter.COMPLETED)
        assertEquals(2, result.size)
        assertTrue(result.all { it.isCompleted })
    }

    @Test
    fun `PENDING filter returns only pending tasks`() {
        val result = filterTasks(sampleTasks, TaskFilter.PENDING)
        assertEquals(3, result.size)
        assertTrue(result.none { it.isCompleted })
    }

    @Test
    fun `filter on empty list returns empty list`() {
        val result = filterTasks(emptyList(), TaskFilter.COMPLETED)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `COMPLETED filter on all-pending list returns empty`() {
        val allPending = sampleTasks.map { it.copy(isCompleted = false) }
        val result = filterTasks(allPending, TaskFilter.COMPLETED)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `PENDING filter on all-completed list returns empty`() {
        val allCompleted = sampleTasks.map { it.copy(isCompleted = true) }
        val result = filterTasks(allCompleted, TaskFilter.PENDING)
        assertTrue(result.isEmpty())
    }
}
