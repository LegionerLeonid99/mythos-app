package com.example.todoapp.domain.model

import androidx.compose.ui.graphics.Color

/**
 * Predefined tags for tasks.
 */
enum class TaskTag(val displayName: String, val color: Color) {
    HOME("Home", Color(0xFF4CAF50)),
    WORK("Work", Color(0xFF2196F3)),
    URGENT("Urgent", Color(0xFFF44336)),
    IDEA("Idea", Color(0xFFFFEB3B)),
    PROJECT("Proj", Color(0xFF9C27B0));

    companion object {
        fun fromString(value: String): TaskTag? =
            entries.find { it.displayName.equals(value, ignoreCase = true) }
    }
}
