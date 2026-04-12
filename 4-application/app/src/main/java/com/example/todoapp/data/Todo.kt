package com.example.todoapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data model & Room entity for a single to-do item.
 *
 * @param id          Auto-generated primary key.
 * @param title       The task description entered by the user.
 * @param isCompleted Whether the task has been checked off.
 * @param createdAt   Epoch timestamp used to sort newest-first.
 * @param dueDate     Optional epoch timestamp for the task deadline.
 * @param category    Category name (maps to [TaskCategory] enum in domain).
 * @param priority    Priority level 0–3 (maps to [TaskPriority] enum in domain).
 * @param tags        Free-form tags; stored as comma-separated string via [Converters].
 */
@Entity(tableName = "todos")
data class Todo(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val dueDate: Long? = null,
    // ── New fields (v3) — defaults ensure backward compatibility ─────
    val category: String = "General",
    val priority: Int = 0,
    val tags: List<String> = emptyList()
)
