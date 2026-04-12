package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import com.example.todoapp.domain.model.TaskSortOrder
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [SortTasksUseCase].
 * Pure function — no mocks needed.
 */
class SortTasksUseCaseTest {

    private lateinit var sortTasks: SortTasksUseCase
    private val now = System.currentTimeMillis()

    @Before
    fun setup() {
        sortTasks = SortTasksUseCase()
    }

    @Test
    fun `BY_CREATION_DATE sorts newest first`() {
        val tasks = listOf(
            Todo(id = 1, title = "Old",    createdAt = now - 3000),
            Todo(id = 2, title = "Middle", createdAt = now - 1000),
            Todo(id = 3, title = "New",    createdAt = now)
        )
        val result = sortTasks(tasks, TaskSortOrder.BY_CREATION_DATE)
        assertEquals("New",    result[0].title)
        assertEquals("Middle", result[1].title)
        assertEquals("Old",    result[2].title)
    }

    @Test
    fun `BY_DUE_DATE sorts earliest due first, nulls last`() {
        val tasks = listOf(
            Todo(id = 1, title = "No date",  dueDate = null),
            Todo(id = 2, title = "Far",      dueDate = now + 200000),
            Todo(id = 3, title = "Soon",     dueDate = now + 50000)
        )
        val result = sortTasks(tasks, TaskSortOrder.BY_DUE_DATE)
        assertEquals("Soon",    result[0].title)
        assertEquals("Far",     result[1].title)
        assertEquals("No date", result[2].title)
    }

    @Test
    fun `BY_COMPLETION_STATUS sorts pending before completed`() {
        val tasks = listOf(
            Todo(id = 1, title = "Done",    isCompleted = true),
            Todo(id = 2, title = "Pending", isCompleted = false),
            Todo(id = 3, title = "Also done", isCompleted = true)
        )
        val result = sortTasks(tasks, TaskSortOrder.BY_COMPLETION_STATUS)
        assertFalse(result[0].isCompleted)
        assertTrue(result[1].isCompleted)
        assertTrue(result[2].isCompleted)
    }

    @Test
    fun `BY_PRIORITY sorts highest priority first`() {
        val tasks = listOf(
            Todo(id = 1, title = "Low",    priority = 1),
            Todo(id = 2, title = "High",   priority = 3),
            Todo(id = 3, title = "Medium", priority = 2),
            Todo(id = 4, title = "None",   priority = 0)
        )
        val result = sortTasks(tasks, TaskSortOrder.BY_PRIORITY)
        assertEquals(3, result[0].priority) // High
        assertEquals(2, result[1].priority) // Medium
        assertEquals(1, result[2].priority) // Low
        assertEquals(0, result[3].priority) // None
    }

    @Test
    fun `empty list returns empty for all sort orders`() {
        TaskSortOrder.entries.forEach { order ->
            val result = sortTasks(emptyList(), order)
            assertTrue("Sort $order on empty should be empty", result.isEmpty())
        }
    }

    @Test
    fun `single item list returns same item for all sort orders`() {
        val single = listOf(Todo(id = 1, title = "Only"))
        TaskSortOrder.entries.forEach { order ->
            val result = sortTasks(single, order)
            assertEquals(1, result.size)
            assertEquals("Only", result[0].title)
        }
    }
}
