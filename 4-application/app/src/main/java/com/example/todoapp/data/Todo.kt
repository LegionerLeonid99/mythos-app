package com.example.todoapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data model & Room entity for a single to-do item.
 */
@Entity(tableName = "todos")
data class Todo(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val dueDate: Long? = null,
    val completedAt: Long? = null,
    val category: String = "General",
    val priority: Int = 0,
    val tags: List<String> = emptyList(),
    val isDeleted: Boolean = false,
    val estimatedPomodoros: Long? = null,
    val completedPomodoros: Long? = null
)
