package com.example.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.notification.PomodoroNotificationManager
import com.example.todoapp.data.preferences.PomodoroPreferences
import com.example.todoapp.service.PomodoroService
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────────────────────────────────────
// Pomodoro phase definitions
// ─────────────────────────────────────────────────────────────────────────────

enum class PomodoroPhase(val displayName: String) {
    WORK("Focus Time"),
    SHORT_BREAK("Short Break"),
    LONG_BREAK("Long Break")
}

// ─────────────────────────────────────────────────────────────────────────────
// User-configurable interval durations
// ─────────────────────────────────────────────────────────────────────────────

data class PomodoroIntervals(
    val workMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15
) {
    fun durationMsFor(phase: PomodoroPhase): Long = when (phase) {
        PomodoroPhase.WORK        -> workMinutes * 60 * 1000L
        PomodoroPhase.SHORT_BREAK -> shortBreakMinutes * 60 * 1000L
        PomodoroPhase.LONG_BREAK  -> longBreakMinutes * 60 * 1000L
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Immutable UI state
// ─────────────────────────────────────────────────────────────────────────────

data class PomodoroUiState(
    val phase: PomodoroPhase = PomodoroPhase.WORK,
    val timeRemainingMs: Long = 25 * 60 * 1000L,
    val isRunning: Boolean = false,
    val sessionsCompleted: Int = 0,
    val selectedTaskTitle: String? = null,
    val selectedTaskId: Int? = null,
    val estimatedPomodoros: Long? = null,
    val completedPomodoros: Long? = null,
    val intervals: PomodoroIntervals = PomodoroIntervals()
) {
    /** 1.0 = full ring, 0.0 = empty ring (counts down). */
    val progress: Float
        get() {
            val total = intervals.durationMsFor(phase)
            return if (total > 0) timeRemainingMs.toFloat() / total else 0f
        }

    /** Formatted as MM:SS. */
    val timeFormatted: String
        get() {
            val totalSeconds = (timeRemainingMs + 999) / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return "%02d:%02d".format(minutes, seconds)
        }
}

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Pure timer logic.
 *
 * Phases rotate: WORK → SHORT_BREAK → … → (every 4th) LONG_BREAK → WORK
 * Intervals are user-editable and take effect on the next phase transition
 * or when the timer is reset.
 */
class PomodoroViewModel(
    private val repository: PomodoroPreferences,
    private val notificationManager: PomodoroNotificationManager? = null
) : ViewModel() {

    private val _state = MutableStateFlow(PomodoroUiState())
    val state: StateFlow<PomodoroUiState> = _state.asStateFlow()

    // Load persisted values on startup
    init {
        viewModelScope.launch {
            repository.pomodoroSettingsFlow.collect { settings ->
                _state.update { it.copy(
                    intervals = PomodoroIntervals(
                        settings.workMinutes,
                        settings.shortBreakMinutes,
                        settings.longBreakMinutes
                    ),
                    sessionsCompleted = settings.sessionsCompleted,
                    // Update current time if timer isn't running
                    timeRemainingMs = if (!it.isRunning) {
                        PomodoroIntervals(
                            settings.workMinutes,
                            settings.shortBreakMinutes,
                            settings.longBreakMinutes
                        ).durationMsFor(it.phase)
                    } else it.timeRemainingMs
                )}
            }
        }

        // Sync with Service state
        viewModelScope.launch {
            PomodoroService.remainingTimeMs.collect { time ->
                _state.update { 
                    if (it.isRunning) it.copy(timeRemainingMs = time) else it 
                }
            }
        }

        viewModelScope.launch {
            PomodoroService.isRunning.collect { running ->
                val wasRunning = _state.value.isRunning
                
                // If the service stopped but the VM thinks it's still running, it likely finished
                if (wasRunning && !running && _state.value.timeRemainingMs <= 1000) {
                    _state.update { it.copy(isRunning = false) }
                    onTimerComplete()
                } else {
                    // Sync state with service
                    _state.update { it.copy(isRunning = running) }
                }
            }
        }
    }

    // Helper to save current state to disk
    private fun persistIntervals(intervals: PomodoroIntervals) {
        viewModelScope.launch {
            repository.saveIntervals(
                intervals.workMinutes,
                intervals.shortBreakMinutes,
                intervals.longBreakMinutes
            )
        }
    }
    

    private var timerJob: Job? = null

    // ── Timer controls ───────────────────────────────────────────────────
    
    fun startTimer(context: android.content.Context) {
        if (_state.value.isRunning) return
        
        val duration = _state.value.timeRemainingMs

        // Optimistically update UI
        _state.update { it.copy(isRunning = true) }

        // START THE FOREGROUND SERVICE WITH DURATION
        val intent = android.content.Intent(context, PomodoroService::class.java).apply {
            action = "START"
            putExtra("DURATION_MS", duration)
        }
        context.startForegroundService(intent)
    }

    fun pauseTimer(context: android.content.Context) {
        // Optimistically update UI
        _state.update { it.copy(isRunning = false) }

        // STOP THE SERVICE
        val intent = android.content.Intent(context, PomodoroService::class.java).apply {
            action = "STOP"
        }
        context.startService(intent)
    }

    fun resetTimer() {
        timerJob?.cancel()
        val intervals = _state.value.intervals
        _state.update {
            it.copy(
                timeRemainingMs = intervals.durationMsFor(it.phase),
                isRunning = false
            )
        }
    }

    fun skipPhase() {
        timerJob?.cancel()
        onTimerComplete()
    }

    fun selectTask(taskId: Int?, title: String?, estimated: Long?, completed: Long?) {
        _state.update { it.copy(
            selectedTaskId = taskId,
            selectedTaskTitle = title,
            estimatedPomodoros = estimated,
            completedPomodoros = completed
        ) }
    }

    fun updateEstimatedPomodoros(estimated: Long) {
        _state.update { it.copy(estimatedPomodoros = estimated) }
    }

    // ── Interval editing ─────────────────────────────────────────────────

    fun setWorkMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(1, 120)
        _state.update { state ->
            val newIntervals = state.intervals.copy(workMinutes = clamped)
            persistIntervals(newIntervals) // Triggers save
            val newRemaining = if (!state.isRunning && state.phase == PomodoroPhase.WORK)
                newIntervals.durationMsFor(PomodoroPhase.WORK) else state.timeRemainingMs
            state.copy(intervals = newIntervals, timeRemainingMs = newRemaining)
        }
    }
    
    fun setShortBreakMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(1, 60)
        _state.update { state ->
            val newIntervals = state.intervals.copy(shortBreakMinutes = clamped)
            persistIntervals(newIntervals) // Triggers save
            val newRemaining = if (!state.isRunning && state.phase == PomodoroPhase.SHORT_BREAK)
                newIntervals.durationMsFor(PomodoroPhase.SHORT_BREAK) else state.timeRemainingMs
            state.copy(intervals = newIntervals, timeRemainingMs = newRemaining)
        }
    }

    fun setLongBreakMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(1, 60)
        _state.update { state ->
            val newIntervals = state.intervals.copy(longBreakMinutes = clamped)
            persistIntervals(newIntervals) // Triggers save
            val newRemaining = if (!state.isRunning && state.phase == PomodoroPhase.LONG_BREAK)
                newIntervals.durationMsFor(PomodoroPhase.LONG_BREAK) else state.timeRemainingMs
            state.copy(intervals = newIntervals, timeRemainingMs = newRemaining)
        }
    }

    // ── Internal ─────────────────────────────────────────────────────────

    private fun onTimerComplete() {
        val current = _state.value
        val intervals = current.intervals
        val completedPhase = current.phase
        
        val nextPhase = when (completedPhase) {
            PomodoroPhase.WORK -> {
                val sessions = current.sessionsCompleted + 1
                if (sessions % 4 == 0) PomodoroPhase.LONG_BREAK
                else PomodoroPhase.SHORT_BREAK
            }
            PomodoroPhase.SHORT_BREAK, PomodoroPhase.LONG_BREAK -> PomodoroPhase.WORK
        }

        notificationManager?.showPhaseCompleteNotification(completedPhase, nextPhase)

        val newSessionsCompleted = if (completedPhase == PomodoroPhase.WORK) current.sessionsCompleted + 1 else current.sessionsCompleted
        
        if (completedPhase == PomodoroPhase.WORK) {
            viewModelScope.launch {
                repository.saveSessionsCompleted(newSessionsCompleted)
            }
        }

        _state.update {
            it.copy(
                phase = nextPhase,
                timeRemainingMs = intervals.durationMsFor(nextPhase),
                isRunning = false,
                sessionsCompleted = newSessionsCompleted
            )
        }
    }
    
    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}

class PomodoroViewModelFactory(
    private val repository: PomodoroPreferences,
    private val notificationManager: PomodoroNotificationManager
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PomodoroViewModel::class.java)) {
            return PomodoroViewModel(repository, notificationManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
