package com.example.todoapp.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.Todo
import com.example.todoapp.ui.theme.TodoAppTheme
import com.example.todoapp.viewmodel.PomodoroIntervals
import com.example.todoapp.viewmodel.PomodoroPhase
import com.example.todoapp.viewmodel.PomodoroUiState
import com.example.todoapp.viewmodel.PomodoroViewModel
import com.example.todoapp.viewmodel.TodoViewModel

// ─────────────────────────────────────────────────────────────────────────────
// Root screen — wired to the ViewModel
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun PomodoroScreen(
    viewModel: PomodoroViewModel,
    availableTasks: List<Todo>,
    todoViewModel: TodoViewModel,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val state by viewModel.state.collectAsState()
    val todoState by todoViewModel.uiState.collectAsState()


    //Sync the focused task with TodoViewModel
    val focusedTask = remember(todoState.todos, todoState.focusedTaskId) {
        todoState.todos.find { it.id.toLong() == todoState.focusedTaskId }
    }

    LaunchedEffect(focusedTask) {
        viewModel.selectTask(
            taskId = focusedTask?.id,
            title = focusedTask?.title,
            estimated = focusedTask?.estimatedPomodoros,
            completed = focusedTask?.completedPomodoros
        )
    }

    // Increment completed pomodoros when a session finishes
    LaunchedEffect(state.sessionsCompleted) {
        if (state.sessionsCompleted > 0 && (state.phase == PomodoroPhase.SHORT_BREAK || state.phase == PomodoroPhase.LONG_BREAK)) {
            state.selectedTaskId?.let { id ->
                todoViewModel.incrementCompletedPomodoro(id)
            }
        }
    }

    PomodoroScreenContent(
        state              = state,
        availableTasks     = availableTasks,
        onStart            = { viewModel.startTimer(context) },
        onPause            = { viewModel.pauseTimer(context) },
        onReset            = viewModel::resetTimer,
        onSkip             = viewModel::skipPhase,
        onSelectTask       = { task ->
            // When selecting a task in Pomodoro, also update focus in TodoViewModel
            viewModel.selectTask(
                taskId = task?.id,
                title = task?.title,
                estimated = task?.estimatedPomodoros,
                completed = task?.completedPomodoros
            )
            todoViewModel.onTaskFocused(task?.id?.toLong())
        },
        onSetWorkMinutes   = viewModel::setWorkMinutes,
        onSetShortBreak    = viewModel::setShortBreakMinutes,
        onSetLongBreak     = viewModel::setLongBreakMinutes,
        onUpdateEstimated  = { taskId, count ->
            todoViewModel.updatePomodoroCounts(taskId, null, count)
            viewModel.updateEstimatedPomodoros(count)
        },
        modifier           = modifier
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Stateless content
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroScreenContent(
    state: PomodoroUiState,
    availableTasks: List<Todo>,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onSkip: () -> Unit,
    onSelectTask: (Todo?) -> Unit,
    onSetWorkMinutes: (Int) -> Unit,
    onSetShortBreak: (Int) -> Unit,
    onSetLongBreak: (Int) -> Unit,
    onUpdateEstimated: (Int, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showIntervalsDialog by remember { mutableStateOf(false) }

    val phaseColor by animateColorAsState(
        targetValue = when (state.phase) {
            PomodoroPhase.WORK        -> MaterialTheme.colorScheme.primary
            PomodoroPhase.SHORT_BREAK -> MaterialTheme.colorScheme.tertiary
            PomodoroPhase.LONG_BREAK  -> MaterialTheme.colorScheme.secondary
        },
        animationSpec = tween(400),
        label = "phaseColor"
    )

    // ── Intervals edit dialog ────────────────────────────────────────────
    if (showIntervalsDialog) {
        IntervalsEditDialog(
            intervals       = state.intervals,
            onSetWork       = onSetWorkMinutes,
            onSetShortBreak = onSetShortBreak,
            onSetLongBreak  = onSetLongBreak,
            onDismiss       = { showIntervalsDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pomodoro Focus", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showIntervalsDialog = true }) {
                        Icon(Icons.Default.Tune, contentDescription = "Edit intervals")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // ── Phase indicator chip ─────────────────────────────────────
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = phaseColor.copy(alpha = 0.12f)
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = when (state.phase) {
                            PomodoroPhase.WORK        -> Icons.Default.Edit
                            PomodoroPhase.SHORT_BREAK -> Icons.Default.FreeBreakfast
                            PomodoroPhase.LONG_BREAK  -> Icons.Default.Weekend
                        },
                        contentDescription = null,
                        tint = phaseColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        state.phase.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = phaseColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // ── Interval summary chips ───────────────────────────────────
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IntervalChip(
                    label = "Focus",
                    minutes = state.intervals.workMinutes,
                    isActive = state.phase == PomodoroPhase.WORK,
                    color = MaterialTheme.colorScheme.primary,
                    onClick = { showIntervalsDialog = true },
                    modifier = Modifier.weight(1f)
                )
                IntervalChip(
                    label = "Short",
                    minutes = state.intervals.shortBreakMinutes,
                    isActive = state.phase == PomodoroPhase.SHORT_BREAK,
                    color = MaterialTheme.colorScheme.tertiary,
                    onClick = { showIntervalsDialog = true },
                    modifier = Modifier.weight(1f)
                )
                IntervalChip(
                    label = "Long",
                    minutes = state.intervals.longBreakMinutes,
                    isActive = state.phase == PomodoroPhase.LONG_BREAK,
                    color = MaterialTheme.colorScheme.secondary,
                    onClick = { showIntervalsDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // ── Timer ring ───────────────────────────────────────────────
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(260.dp)
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = phaseColor.copy(alpha = 0.1f),
                    strokeWidth = 14.dp,
                    trackColor = Color.Transparent
                )
                CircularProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier.fillMaxSize(),
                    color = phaseColor,
                    strokeWidth = 14.dp,
                    trackColor = Color.Transparent,
                    strokeCap = StrokeCap.Round
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        state.timeFormatted,
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Light,
                        color = phaseColor
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${state.sessionsCompleted} sessions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ── Session progress dots ────────────────────────────────────
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (i < (state.sessionsCompleted % 4)) phaseColor
                                else phaseColor.copy(alpha = 0.2f)
                            )
                    )
                }
            }

            // ── Controls ─────────────────────────────────────────────────
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedIconButton(
                    onClick = onReset,
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset")
                }

                LargeFloatingActionButton(
                    onClick = { if (state.isRunning) onPause() else onStart() },
                    containerColor = phaseColor,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = if (state.isRunning) Icons.Default.Pause
                                      else Icons.Default.PlayArrow,
                        contentDescription = if (state.isRunning) "Pause" else "Start",
                        modifier = Modifier.size(36.dp)
                    )
                }

                OutlinedIconButton(
                    onClick = onSkip,
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Skip phase")
                }
            }

            // ── Focus task card ──────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.FlagCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "Focus Task",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))

                    if (state.selectedTaskTitle != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = phaseColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    state.selectedTaskTitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onSelectTask(null) }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Clear task",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // ── Pomodoro Count & Estimator ───────────────────
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        "Pomodoros",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "${state.completedPomodoros ?: 0} / ${state.estimatedPomodoros ?: "-"}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "Estimate:",
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    FilledTonalIconButton(
                                        onClick = {
                                            val current = state.estimatedPomodoros ?: 0L
                                            if (current > 0) onUpdateEstimated(state.selectedTaskId!!, current - 1)
                                        },
                                        modifier = Modifier.size(32.dp),
                                        enabled = (state.estimatedPomodoros ?: 0L) > 0
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    FilledTonalIconButton(
                                        onClick = {
                                            val current = state.estimatedPomodoros ?: 0L
                                            onUpdateEstimated(state.selectedTaskId!!, current + 1)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    } else {
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = it }
                        ) {
                            OutlinedTextField(
                                value = "",
                                onValueChange = {},
                                readOnly = true,
                                placeholder = { Text("Select a task to focus on\u2026") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                singleLine = true
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                val pendingTasks = availableTasks.filter { !it.isCompleted }
                                if (pendingTasks.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("No pending tasks") },
                                        onClick = { expanded = false },
                                        enabled = false
                                    )
                                } else {
                                    pendingTasks.forEach { task ->
                                        DropdownMenuItem(
                                            text = { Text(task.title) },
                                            onClick = {
                                                onSelectTask(task)
                                                expanded = false
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.RadioButtonUnchecked,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Interval chip — tappable, shows current minutes
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun IntervalChip(
    label: String,
    minutes: Int,
    isActive: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) color.copy(alpha = 0.15f)
                             else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) color else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "${minutes}m",
                style = MaterialTheme.typography.titleMedium,
                color = if (isActive) color else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Intervals edit dialog — stepper controls for each interval
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun IntervalsEditDialog(
    intervals: PomodoroIntervals,
    onSetWork: (Int) -> Unit,
    onSetShortBreak: (Int) -> Unit,
    onSetLongBreak: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        },
        icon = { Icon(Icons.Default.Tune, contentDescription = null) },
        title = { Text("Edit Intervals") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                IntervalStepper(
                    label   = "Focus Time",
                    icon    = Icons.Default.Edit,
                    minutes = intervals.workMinutes,
                    min     = 1,
                    max     = 120,
                    color   = MaterialTheme.colorScheme.primary,
                    onValueChange = onSetWork
                )
                HorizontalDivider()
                IntervalStepper(
                    label   = "Short Break",
                    icon    = Icons.Default.FreeBreakfast,
                    minutes = intervals.shortBreakMinutes,
                    min     = 1,
                    max     = 60,
                    color   = MaterialTheme.colorScheme.tertiary,
                    onValueChange = onSetShortBreak
                )
                HorizontalDivider()
                IntervalStepper(
                    label   = "Long Break",
                    icon    = Icons.Default.Weekend,
                    minutes = intervals.longBreakMinutes,
                    min     = 1,
                    max     = 60,
                    color   = MaterialTheme.colorScheme.secondary,
                    onValueChange = onSetLongBreak
                )
            }
        }
    )
}

@Composable
private fun IntervalStepper(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    minutes: Int,
    min: Int,
    max: Int,
    color: Color,
    onValueChange: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                "$minutes min",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Stepper buttons
        FilledTonalIconButton(
            onClick = { if (minutes > min) onValueChange(minutes - 1) },
            enabled = minutes > min,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(4.dp))
        Text(
            "$minutes",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.widthIn(min = 32.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.width(4.dp))
        FilledTonalIconButton(
            onClick = { if (minutes < max) onValueChange(minutes + 1) },
            enabled = minutes < max,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Previews
// ─────────────────────────────────────────────────────────────────────────────

@Preview(showBackground = true, name = "Pomodoro - Work Phase")
@Composable
fun PomodoroWorkPreview() {
    TodoAppTheme {
        PomodoroScreenContent(
            state = PomodoroUiState(
                phase = PomodoroPhase.WORK,
                timeRemainingMs = 18 * 60 * 1000L,
                isRunning = true,
                sessionsCompleted = 2,
                selectedTaskTitle = "Finish project report"
            ),
            availableTasks = emptyList(),
            onStart = {}, onPause = {}, onReset = {},
            onSkip = {}, onSelectTask = {},
            onSetWorkMinutes = {}, onSetShortBreak = {}, onSetLongBreak = {},
            onUpdateEstimated = { _, _ -> }
        )
    }
}

@Preview(showBackground = true, name = "Pomodoro - Break Phase")
@Composable
fun PomodoroBreakPreview() {
    TodoAppTheme {
        PomodoroScreenContent(
            state = PomodoroUiState(
                phase = PomodoroPhase.SHORT_BREAK,
                timeRemainingMs = 3 * 60 * 1000L,
                isRunning = false,
                sessionsCompleted = 3
            ),
            availableTasks = listOf(
                Todo(id = 1, title = "Buy groceries"),
                Todo(id = 2, title = "Read book")
            ),
            onStart = {}, onPause = {}, onReset = {},
            onSkip = {}, onSelectTask = {},
            onSetWorkMinutes = {}, onSetShortBreak = {}, onSetLongBreak = {},
            onUpdateEstimated = { _, _ -> }
        )
    }
}
