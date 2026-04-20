package com.example.todoapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.todoapp.data.converter.Converters

/**
 * Singleton Room database that holds the [Todo] table.
 *
 * Pattern: double-checked locking with @Volatile so the instance is
 * safely shared across threads without unnecessary synchronisation.
 *
 * Version history:
 *  - v1: Initial schema (title, isCompleted, createdAt)
 *  - v2: Added dueDate
 *  - v3: Added category, priority, tags (with TypeConverters)
 *  - v4: Added completedAt
 *  - v5: Added isDeleted
 *  - v6: Added estimatedPomodoros, completedPomodoros
 */
@Database(
    entities = [Todo::class],
    version = 6,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TodoDatabase : RoomDatabase() {

    abstract fun todoDao(): TodoDao

    companion object {
        @Volatile
        private var INSTANCE: TodoDatabase? = null

        fun getDatabase(context: Context): TodoDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    TodoDatabase::class.java,
                    "todo_database"
                )
                .fallbackToDestructiveMigration() // Reset DB on schema change during development
                .build()
                .also { INSTANCE = it }
            }
    }
}
