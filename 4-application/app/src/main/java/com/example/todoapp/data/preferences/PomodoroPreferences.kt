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
        private val SESSIONS_COMPLETED = intPreferencesKey("sessions_completed")
    }

    val pomodoroSettingsFlow: Flow<PomodoroSettings> = dataStore.data.map { prefs ->
        PomodoroSettings(
            workMinutes = prefs[WORK_MIN] ?: 25,
            shortBreakMinutes = prefs[SHORT_MIN] ?: 5,
            longBreakMinutes = prefs[LONG_MIN] ?: 15,
            sessionsCompleted = prefs[SESSIONS_COMPLETED] ?: 0
        )
    }

    suspend fun saveIntervals(work: Int, short: Int, long: Int) {
        dataStore.edit { prefs ->
            prefs[WORK_MIN] = work
            prefs[SHORT_MIN] = short
            prefs[LONG_MIN] = long
        }
    }

    suspend fun saveSessionsCompleted(count: Int) {
        dataStore.edit { prefs ->
            prefs[SESSIONS_COMPLETED] = count
        }
    }
}

data class PomodoroSettings(
    val workMinutes: Int,
    val shortBreakMinutes: Int,
    val longBreakMinutes: Int,
    val sessionsCompleted: Int
)
