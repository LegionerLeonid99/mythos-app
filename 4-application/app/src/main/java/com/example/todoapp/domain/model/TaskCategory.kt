package com.example.todoapp.domain.model

/**
 * Predefined task categories for organizing todos.
 * Stored as the enum [name] in Room (String column).
 */
enum class TaskCategory(val displayName: String) {
    GENERAL("General"),
    WORK("Work"),
    PERSONAL("Personal"),
    SHOPPING("Shopping"),
    HEALTH("Health"),
    EDUCATION("Education");

    companion object {
        fun fromString(value: String): TaskCategory =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: GENERAL
    }
}
