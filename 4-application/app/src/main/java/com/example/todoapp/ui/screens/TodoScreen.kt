package com.example.todoapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapp.data.Todo
import com.example.todoapp.domain.model.TaskCategory
import com.example.todoapp.domain.model.TaskFilter
import com.example.todoapp.domain.model.TaskPriority
import com.example.todoapp.domain.model.TaskSortOrder
import com.example.todoapp.ui.theme.TodoAppTheme
import com.example.todoapp.viewmodel.TodoUiState
import com.example.todoapp.viewmodel.TodoViewModel
import java.text.SimpleDateFormat
import java.util.*

// ─────────────────────────────────────────────────────────────────────────────
// Root screen — wired to the ViewModel
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun TodoScreen(viewModel: TodoViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    TodoScreenContent(
        uiState        = uiState,
        onAddTodo      = viewModel::addTodo,
        onToggleTodo   = viewModel::toggleTodo,
        onDeleteTodo   = viewModel::deleteTodo,
        onFilterSelect = viewModel::setFilter,
        onSortSelect   = viewModel::setSortOrder,
        onSearchQuery  = viewModel::setSearchQuery,
        onUndo         = viewModel::undoLastAction,
        onClearUndo    = viewModel::clearUndoAction
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Stateless content — fully previewable
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreenContent(
    uiState: TodoUiState,
    onAddTodo: (String, Long?, String, Int, List<String>) -> Unit,
    onToggleTodo: (Todo) -> Unit,
    onDeleteTodo: (Todo) -> Unit,
    onFilterSelect: (TaskFilter) -> Unit,
    onSortSelect: (TaskSortOrder) -> Unit,
    onSearchQuery: (String) -> Unit,
    onUndo: () -> Unit,
    onClearUndo: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var selectedTime by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var isSearchActive by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val datePickerState = rememberDatePickerState()

    val combinedDueDateTime by remember {
        derivedStateOf {
            selectedDate?.let { dateMillis ->
                val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
                selectedTime?.let { (h, m) ->
                    cal.set(Calendar.HOUR_OF_DAY, h)
                    cal.set(Calendar.MINUTE, m)
                    cal.set(Calendar.SECOND, 0)
                    cal.set(Calendar.MILLISECOND, 0)
                }
                cal.timeInMillis
            }
        }
    }

    // ── Undo Snackbar ────────────────────────────────────────────────────
    LaunchedEffect(uiState.undoAction) {
        uiState.undoAction?.let { action ->
            val result = snackbarHostState.showSnackbar(
                message     = action.message,
                actionLabel = "Undo",
                duration    = SnackbarDuration.Short
            )
            when (result) {
                SnackbarResult.ActionPerformed -> onUndo()
                SnackbarResult.Dismissed       -> onClearUndo()
            }
        }
    }

    // ── Date picker dialog ───────────────────────────────────────────────
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDate = datePickerState.selectedDateMillis
                    showDatePicker = false
                    showTimePicker = true
                }) { Text("Next") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // ── Time picker dialog ───────────────────────────────────────────────
    if (showTimePicker) {
        TimePickerDialog(
            onDismiss = { showTimePicker = false },
            onConfirm = { hour, minute ->
                selectedTime = Pair(hour, minute)
                showTimePicker = false
            }
        )
    }

    Scaffold(
        topBar = {
            TasksTopBar(
                isSearchActive = isSearchActive,
                searchQuery    = uiState.searchQuery,
                onSearchQueryChange = onSearchQuery,
                onToggleSearch = {
                    isSearchActive = !isSearchActive
                    if (!isSearchActive) onSearchQuery("")
                },
                selectedSort = uiState.sortOrder,
                onSortSelect = onSortSelect
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── 1. Greeting header ───────────────────────────────────────
            item(key = "greeting") {
                GreetingHeader()
            }

            // ── 2. Daily Task summary card ───────────────────────────────
            item(key = "summary") {
                DailySummaryCard(
                    totalCount     = uiState.totalCount,
                    completedCount = uiState.completedCount
                )
            }

            // ── 3. Quick statistics section ──────────────────────────────
            if (uiState.totalCount > 0) {
                item(key = "stats") {
                    StatisticsSection(todos = uiState.todos, total = uiState.totalCount)
                }
            }

            // ── 4. Filter chips ──────────────────────────────────────────
            item(key = "filters") {
                FilterChipsRow(
                    selectedFilter = uiState.filter,
                    onFilterSelect = onFilterSelect
                )
            }

            // ── 5. Task input ────────────────────────────────────────────
            item(key = "input") {
                TaskInputSection(
                    value           = inputText,
                    onValueChange   = { inputText = it },
                    onAddClick      = { title, dueDate, category, priority, tags ->
                        onAddTodo(title, dueDate, category, priority, tags)
                        inputText = ""
                        selectedDate = null
                        selectedTime = null
                    },
                    combinedDueDateTime = combinedDueDateTime,
                    hasTime         = selectedTime != null,
                    onDateTimeClick = { showDatePicker = true },
                    onClearDateTime = {
                        selectedDate = null
                        selectedTime = null
                    }
                )
            }

            // ── 6. Ongoing task highlight ────────────────────────────────
            val ongoingTask = uiState.todos.firstOrNull { !it.isCompleted && it.dueDate != null }
            if (ongoingTask != null) {
                item(key = "ongoing") {
                    OngoingTaskCard(todo = ongoingTask, onToggle = onToggleTodo)
                }
            }

            // ── 7. Task list or empty state ──────────────────────────────
            if (uiState.todos.isEmpty()) {
                item(key = "empty") { EmptyState() }
            } else {
                item(key = "section_header") {
                    Text(
                        "All Tasks",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(items = uiState.todos, key = { it.id }) { todo ->
                    TodoItem(todo = todo, onToggle = onToggleTodo, onDelete = onDeleteTodo)
                }
            }

            // Bottom spacer for FAB clearance
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Greeting header (inspired by the reference: "Hello, User / Let's do your today task")
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun GreetingHeader() {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else      -> "Good Evening"
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = greeting,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Let's manage your tasks",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        FilledTonalIconButton(
            onClick = {},
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                Icons.Default.AccountCircle,
                contentDescription = "Profile",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Daily Task summary card (reference: "4/6 Task — 67% Done" ring)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DailySummaryCard(totalCount: Int, completedCount: Int) {
    val percentage = if (totalCount > 0) (completedCount * 100) / totalCount else 0
    val progress   = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Your daily tasks",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "$completedCount/$totalCount Task Done",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { /* Could navigate to details */ },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Details", fontSize = 14.sp)
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(80.dp)
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary
                val trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    val gapSize = strokeWidth / 2
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(gapSize, gapSize)

                    // Track
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    // Progress
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Text(
                    "$percentage%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Statistics section (donut chart and text stats)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StatisticsSection(todos: List<Todo>, total: Int) {
    val completed = todos.count { it.isCompleted }
    val overdue = todos.count { !it.isCompleted && it.dueDate != null && it.dueDate < System.currentTimeMillis() }
    val completedPct = if (total > 0) (completed * 100) / total else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Statistics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Mini donut chart
                val primaryColor = MaterialTheme.colorScheme.primary
                val errorColor = MaterialTheme.colorScheme.error
                val outlineColor = MaterialTheme.colorScheme.outlineVariant

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(90.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 10.dp.toPx()
                        val gapSize = strokeWidth / 2
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(gapSize, gapSize)

                        val completedSweep = 360f * completed / total.coerceAtLeast(1)
                        val overdueSweep   = 360f * overdue / total.coerceAtLeast(1)

                        // Ongoing (background)
                        drawArc(
                            color = outlineColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(strokeWidth, cap = StrokeCap.Round)
                        )
                        // Completed
                        drawArc(
                            color = primaryColor,
                            startAngle = -90f,
                            sweepAngle = completedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(strokeWidth, cap = StrokeCap.Round)
                        )
                        // Overdue
                        if (overdueSweep > 0f) {
                            drawArc(
                                color = errorColor,
                                startAngle = -90f + completedSweep,
                                sweepAngle = overdueSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${completedPct}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Done",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.width(24.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatIndicator(label = "Completed", count = completed, color = primaryColor)
                    StatIndicator(label = "Overdue", count = overdue, color = errorColor)
                    StatIndicator(label = "Ongoing", count = total - completed, color = outlineColor)
                }
            }
        }
    }
}

@Composable
private fun StatIndicator(label: String, count: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "$label: ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            count.toString(),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Filter Chips
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterChipsRow(
    selectedFilter: TaskFilter,
    onFilterSelect: (TaskFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TaskFilter.entries.forEach { filter ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick  = { onFilterSelect(filter) },
                label    = { Text(filter.name.lowercase().replaceFirstChar { it.uppercase() }) },
                leadingIcon = if (selectedFilter == filter) {
                    { Icon(Icons.Default.Check, contentDescription = null, Modifier.size(16.dp)) }
                } else null,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Task Input Section
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TaskInputSection(
    value: String,
    onValueChange: (String) -> Unit,
    onAddClick: (String, Long?, String, Int, List<String>) -> Unit,
    combinedDueDateTime: Long?,
    hasTime: Boolean,
    onDateTimeClick: () -> Unit,
    onClearDateTime: () -> Unit
) {
    var showExtraFields by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Work") }
    var selectedPriority by remember { mutableIntStateOf(1) } // 0=Low, 1=Medium, 2=High
    val tags = remember { mutableStateListOf<String>() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("Add a new task...") },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (value.isNotBlank()) onAddClick(value, combinedDueDateTime, selectedCategory, selectedPriority, tags.toList())
                })
            )
            IconButton(onClick = { showExtraFields = !showExtraFields }) {
                Icon(
                    if (showExtraFields) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = "Options"
                )
            }
            FilledIconButton(
                onClick = { if (value.isNotBlank()) onAddClick(value, combinedDueDateTime, selectedCategory, selectedPriority, tags.toList()) },
                enabled = value.isNotBlank(),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }

        AnimatedVisibility(visible = showExtraFields) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                // Priority & Category
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Priority", style = MaterialTheme.typography.labelMedium)
                        Row {
                            listOf("Low", "Med", "High").forEachIndexed { index, label ->
                                FilterChip(
                                    selected = selectedPriority == index,
                                    onClick = { selectedPriority = index },
                                    label = { Text(label, fontSize = 12.sp) },
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Date Time Chip
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssistChip(
                        onClick = onDateTimeClick,
                        label = {
                            Text(
                                if (combinedDueDateTime != null) {
                                    val fmt = if (hasTime) "MMM d, HH:mm" else "MMM d"
                                    SimpleDateFormat(fmt, Locale.getDefault()).format(Date(combinedDueDateTime))
                                } else "Set Due Date"
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Event, null, Modifier.size(18.dp)) },
                        trailingIcon = if (combinedDueDateTime != null) {
                            {
                                IconButton(onClick = onClearDateTime, modifier = Modifier.size(16.dp)) {
                                    Icon(Icons.Default.Close, null)
                                }
                            }
                        } else null
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Ongoing Task Card (Reference style)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun OngoingTaskCard(todo: Todo, onToggle: (Todo) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.PlayCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Ongoing Task",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    todo.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = { onToggle(todo) }) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = "Complete")
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Todo Item
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TodoItem(
    todo: Todo,
    onToggle: (Todo) -> Unit,
    onDelete: (Todo) -> Unit
) {
    var showDelete by remember { mutableStateOf(false) }

    Surface(
        onClick = { showDelete = !showDelete },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = todo.isCompleted,
                onCheckedChange = { onToggle(todo) }
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else null,
                    color = if (todo.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else Color.Unspecified
                )
                if (todo.dueDate != null) {
                    val isOverdue = !todo.isCompleted && todo.dueDate < System.currentTimeMillis()
                    Text(
                        text = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(todo.dueDate)),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showDelete) {
                IconButton(onClick = { onDelete(todo) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            } else {
                val priorityColor = when (todo.priority) {
                    2 -> MaterialTheme.colorScheme.error
                    1 -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outline
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(priorityColor)
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Empty State
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.TaskAlt,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.outlineVariant
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "No tasks found",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            "Try changing your filter or add a new task",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Top Bar
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TasksTopBar(
    isSearchActive: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onToggleSearch: () -> Unit,
    selectedSort: TaskSortOrder,
    onSortSelect: (TaskSortOrder) -> Unit
) {
    TopAppBar(
        title = {
            if (isSearchActive) {
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search tasks...") },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text("My Tasks", fontWeight = FontWeight.Bold)
            }
        },
        actions = {
            IconButton(onClick = onToggleSearch) {
                Icon(if (isSearchActive) Icons.Default.Close else Icons.Default.Search, contentDescription = "Search")
            }
            var showSortMenu by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { showSortMenu = true }) {
                    Icon(Icons.Default.Sort, contentDescription = "Sort")
                }
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    TaskSortOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = { Text(order.name.lowercase().replaceFirstChar { it.uppercase() }) },
                            onClick = {
                                onSortSelect(order)
                                showSortMenu = false
                            },
                            leadingIcon = {
                                if (selectedSort == order) Icon(Icons.Default.Check, null)
                            }
                        )
                    }
                }
            }
        }
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Helpers
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun TimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val calendar = Calendar.getInstance()
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val minute = calendar.get(Calendar.MINUTE)

    // Simplified for this template — in real app use Material 3 TimePicker
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(hour, minute) }) { Text("OK") }
        },
        title = { Text("Select Time") },
        text = { Text("Using current time for demo: $hour:$minute") }
    )
}
