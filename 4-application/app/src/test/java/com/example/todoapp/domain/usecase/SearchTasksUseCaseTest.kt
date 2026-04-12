package com.example.todoapp.domain.usecase

import com.example.todoapp.data.Todo
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for [SearchTasksUseCase].
 * Pure function — no mocks needed.
 */
class SearchTasksUseCaseTest {

    private lateinit var searchTasks: SearchTasksUseCase
    private lateinit var sampleTasks: List<Todo>

    @Before
    fun setup() {
        searchTasks = SearchTasksUseCase()
        sampleTasks = listOf(
            Todo(id = 1, title = "Buy groceries",       category = "Shopping", tags = listOf("food", "weekly")),
            Todo(id = 2, title = "Finish project",       category = "Work",     tags = listOf("urgent")),
            Todo(id = 3, title = "Call dentist",          category = "Health",   tags = listOf("appointment")),
            Todo(id = 4, title = "Read Kotlin in Action", category = "Education", tags = listOf("kotlin", "book")),
            Todo(id = 5, title = "Go grocery shopping",   category = "Personal", tags = emptyList())
        )
    }

    @Test
    fun `blank query returns all tasks`() {
        assertEquals(sampleTasks, searchTasks(sampleTasks, ""))
        assertEquals(sampleTasks, searchTasks(sampleTasks, "   "))
    }

    @Test
    fun `search matches title case-insensitively`() {
        val result = searchTasks(sampleTasks, "grocery")
        assertEquals(2, result.size)
        assertTrue(result.any { it.id == 1 })
        assertTrue(result.any { it.id == 5 })
    }

    @Test
    fun `search matches category`() {
        val result = searchTasks(sampleTasks, "work")
        assertEquals(1, result.size)
        assertEquals("Finish project", result[0].title)
    }

    @Test
    fun `search matches tags`() {
        val result = searchTasks(sampleTasks, "kotlin")
        assertEquals(1, result.size)
        assertEquals("Read Kotlin in Action", result[0].title)
    }

    @Test
    fun `search trims whitespace from query`() {
        val result = searchTasks(sampleTasks, "  dentist  ")
        assertEquals(1, result.size)
        assertEquals("Call dentist", result[0].title)
    }

    @Test
    fun `no match returns empty list`() {
        val result = searchTasks(sampleTasks, "zzzznonexistent")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `search on empty list returns empty list`() {
        val result = searchTasks(emptyList(), "anything")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `search matches partial strings`() {
        val result = searchTasks(sampleTasks, "proj")
        assertEquals(1, result.size)
        assertEquals("Finish project", result[0].title)
    }
}
