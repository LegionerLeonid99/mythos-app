package com.example.todoapp.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "pomodoro_settings")

class PomodoroPreferences(context: Context) {
    private val dataStore = context.dataStore

    companion object {
        private val WORK_MIN = intPreferencesKey("work_minutes")
        private val SHORT_MIN = intPreferencesKey("short_minutes")
        private val LONG_MIN = intPreferencesKey("long_minutes")
    }

    val intervalFlow: Flow<Triple<Int, Int, Int>> = dataStore.data.map { prefs ->
        Triple(
            prefs[WORK_MIN] ?: 25,
            prefs[SHORT_MIN] ?: 5,
            prefs[LONG_MIN] ?: 15
        )
    }

    suspend fun saveIntervals(work: Int, short: Int, long: Int) {
        dataStore.edit { prefs ->
            prefs[WORK_MIN] = work
            prefs[SHORT_MIN] = short
            prefs[LONG_MIN] = long
        }
    }
}
