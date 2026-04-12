package com.example.todoapp.data.converter

import androidx.room.TypeConverter

/**
 * Room [TypeConverter]s for types that Room cannot persist natively.
 *
 * Tags are stored as a single comma-separated String column to avoid
 * the complexity of a many-to-many join table for this simple use case.
 */
class Converters {

    @TypeConverter
    fun fromTagList(tags: List<String>): String =
        tags.joinToString(",")

    @TypeConverter
    fun toTagList(data: String): List<String> =
        if (data.isEmpty()) emptyList() else data.split(",")
}
