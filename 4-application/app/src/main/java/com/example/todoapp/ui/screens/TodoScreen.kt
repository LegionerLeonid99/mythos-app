package com.example.todoapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todoapp.data.Todo
import com.example.todoapp.domain.model.TaskFilter
import com.example.todoapp.domain.model.TaskSortOrder
import com.example.todoapp.domain.model.TaskTag
import com.example.todoapp.viewmodel.TodoUiState
import com.example.todoapp.viewmodel.TodoViewModel
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi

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
        onToggleTags   = viewModel::toggleTagsVisibility,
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
    onToggleTags: () -> Unit,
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
                onSortSelect = onSortSelect,
                showTags     = uiState.showTags,
                onToggleTags = onToggleTags,
                streakCount  = uiState.streakCount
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

            // ── 2.1 Streak Card ──────────────────────────────────────────
            item(key = "streak") {
                StreakCard(streakCount = uiState.streakCount, completedDates = uiState.completedDates)
            }

            // ── 3. Quick statistics section ──────────────────────────────
            if (uiState.totalCount > 0) {
                item(key = "stats") {
                    StatisticsSection(uiState = uiState)
                }
            }

            // ── 4. Filter chips ──────────────────────────────────────────
            item(key = "filters") {
                Column {
                    FilterChipsRow(
                        selectedFilter = uiState.filter,
                        onFilterSelect = onFilterSelect
                    )
                    
                    if (uiState.showTags) {
                        // Tag filter chips
                        val allTags = TaskTag.entries
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            allTags.forEach { tag ->
                                AssistChip(
                                    onClick = {
                                        onSearchQuery(if (uiState.searchQuery == tag.displayName) "" else tag.displayName)
                                    },
                                    label = { Text(tag.displayName, fontSize = 12.sp) },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(tag.color)
                                        )
                                    },
                                    border = if (uiState.searchQuery == tag.displayName)
                                        BorderStroke(2.dp, tag.color)
                                    else null,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ── 5. Task input ────────────────────────────────────────────
            item(key = "input") {
                TaskInputSection(
                    value           = inputText,
                    onValueChange   = { inputText = it },
                    onAddClick      = { title, dueDate, category, priority, tagsList ->
                        onAddTodo(title, dueDate, category, priority, tagsList)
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
                    val headerText = when (uiState.filter) {
                        TaskFilter.ALL -> "All Tasks"
                        TaskFilter.COMPLETED -> "Completed Tasks"
                        TaskFilter.PENDING -> "Pending Tasks"
                        TaskFilter.TRASH -> "Trash"
                    }
                    Text(
                        headerText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(items = uiState.todos, key = { it.id }) { todo ->
                    TodoItem(
                        todo = todo,
                        showTags = uiState.showTags,
                        onToggle = onToggleTodo,
                        onDelete = onDeleteTodo
                    )
                }
            }

            // Bottom spacer for FAB clearance
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Greeting header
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
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Daily Task summary card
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
// Streak Card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StreakCard(streakCount: Int, completedDates: Set<Long>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                   Column(horizontalAlignment = Alignment.CenterHorizontally) {
                       Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFFA500))
                       Text(streakCount.toString(), fontWeight = FontWeight.Bold)
                   }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Streak", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Complete a task every day to build your streak", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            
            Spacer(Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val calendar = Calendar.getInstance()
                // Move to the beginning of the week (Monday)
                calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                
                val days = listOf("M", "T", "W", "Th", "F", "Sa", "Su")
                
                days.forEach { dayLabel ->
                    val dateMillis = calendar.timeInMillis
                    val isCompleted = completedDates.any {
                        val compCal = Calendar.getInstance().apply { timeInMillis = it }
                        compCal.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
                        compCal.get(Calendar.DAY_OF_YEAR) == calendar.get(Calendar.DAY_OF_YEAR)
                    }
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(dayLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isCompleted) Color(0xFFFFA500) else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCompleted) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Statistics section
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StatisticsSection(uiState: TodoUiState) {
    val total = uiState.totalCount
    val completed = uiState.completedCount
    val overdue = uiState.overdueCount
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

                        drawArc(
                            color = outlineColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = primaryColor,
                            startAngle = -90f,
                            sweepAngle = completedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(strokeWidth, cap = StrokeCap.Round)
                        )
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
    val tagsState = remember { mutableStateListOf<String>() }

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
                    if (value.isNotBlank()) {
                        onAddClick(value, combinedDueDateTime, selectedCategory, selectedPriority, tagsState.toList())
                        tagsState.clear()
                    }
                })
            )
            IconButton(onClick = { showExtraFields = !showExtraFields }) {
                Icon(
                    if (showExtraFields) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = "Options"
                )
            }
            FilledIconButton(
                onClick = {
                    if (value.isNotBlank()) {
                        onAddClick(value, combinedDueDateTime, selectedCategory, selectedPriority, tagsState.toList())
                        tagsState.clear()
                    }
                },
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
                                    selected = selectedPriority == index + 1,
                                    onClick = { selectedPriority = index + 1 },
                                    label = { Text(label, fontSize = 12.sp) },
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Tags
                Column {
                    @OptIn(ExperimentalLayoutApi::class)
                    Text("Tags", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TaskTag.entries.forEach { tag ->
                            FilterChip(
                                selected = tagsState.contains(tag.displayName),
                                onClick = {
                                    if (tagsState.contains(tag.displayName)) {
                                        tagsState.remove(tag.displayName)
                                    } else {
                                        tagsState.add(tag.displayName)
                                    }
                                },
                                label = { Text(tag.displayName, fontSize = 12.sp) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(tag.color)
                                    )
                                }
                            )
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
// Ongoing Task Card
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
    showTags: Boolean,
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (todo.dueDate != null) {
                        val isOverdue = !todo.isCompleted && todo.dueDate < System.currentTimeMillis()
                        Text(
                            text = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(todo.dueDate)),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (todo.tags.isNotEmpty() && showTags) {
                        if (todo.dueDate != null) Spacer(Modifier.width(8.dp))
                        todo.tags.forEach { tagName ->
                            val tag = TaskTag.fromString(tagName)
                            Box(
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(tag?.color ?: MaterialTheme.colorScheme.outline)
                            )
                        }
                    }
                }
            }

            if (showDelete) {
                IconButton(onClick = { onDelete(todo) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            } else {
                val priorityColor = when (todo.priority) {
                    3 -> MaterialTheme.colorScheme.error
                    2 -> MaterialTheme.colorScheme.primary
                    1 -> Color(0xFF4CAF50)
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
    onSortSelect: (TaskSortOrder) -> Unit,
    showTags: Boolean,
    onToggleTags: () -> Unit,
    streakCount: Int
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("My Tasks", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFFA500), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(streakCount.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        actions = {
            IconButton(onClick = onToggleSearch) {
                Icon(if (isSearchActive) Icons.Default.Close else Icons.Default.Search, contentDescription = "Search")
            }
            IconButton(onClick = onToggleTags) {
                Icon(
                    if (showTags) Icons.Default.Label else Icons.Default.LabelOff,
                    contentDescription = "Toggle Tags"
                )
            }
            var showSortMenu by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { showSortMenu = true }) {
                    Icon(Icons.Default.Sort, contentDescription = "Sort")
                }
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    TaskSortOrder.entries.forEach { order ->
                        DropdownMenuItem(
                            text = { Text(order.displayName) },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    // Get current time for the initial state
    val calendar = Calendar.getInstance()

    // Create and remember the state for the TimePicker
    val timePickerState = rememberTimePickerState(
        initialHour = calendar.get(Calendar.HOUR_OF_DAY),
        initialMinute = calendar.get(Calendar.MINUTE),
        is24Hour = true // Set to false if you want AM/PM format
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    // Pass the newly selected hour and minute when OK is clicked
                    onConfirm(timePickerState.hour, timePickerState.minute)
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Select Time") },
        text = {TimePicker(state = timePickerState)
})
}

