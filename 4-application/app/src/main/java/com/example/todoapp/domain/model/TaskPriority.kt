package com.example.todoapp.domain.model

/**
 * Priority levels for tasks, stored as an [Int] in Room.
 * Higher [level] = higher priority, enabling simple numeric sorting.
 */
enum class TaskPriority(val level: Int, val displayName: String) {
    NONE(0, "None"),
    LOW(1, "Low"),
    MEDIUM(2, "Medium"),
    HIGH(3, "High");

    companion object {
        fun fromLevel(level: Int): TaskPriority =
            entries.find { it.level == level } ?: NONE
    }
}
