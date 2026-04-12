package com.example.todoapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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

    // ── Combine date + time into single millis value ─────────────────────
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
                    showTimePicker = true   // chain to time picker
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
            onDismiss = {
                showTimePicker = false
                // Keep the date even if time is skipped
            },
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
                selectedSort   = uiState.sortOrder,
                onSortSelect   = onSortSelect,
                totalCount     = uiState.totalCount,
                completedCount = uiState.completedCount
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // ── Filter chips ─────────────────────────────────────────────
            FilterChipsRow(
                selectedFilter = uiState.filter,
                onFilterSelect = onFilterSelect
            )

            Spacer(Modifier.height(8.dp))

            // ── Completion progress ──────────────────────────────────────
            if (uiState.totalCount > 0) {
                LinearProgressIndicator(
                    progress = {
                        uiState.completedCount.toFloat() / uiState.totalCount
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(8.dp))
            }

            // ── Task input section ───────────────────────────────────────
            TaskInputSection(
                value          = inputText,
                onValueChange  = { inputText = it },
                onAddClick     = { category, priority, tags ->
                    onAddTodo(inputText, combinedDueDateTime, category, priority, tags)
                    inputText = ""
                    selectedDate = null
                    selectedTime = null
                },
                combinedDueDateTime = combinedDueDateTime,
                hasTime        = selectedTime != null,
                onDateTimeClick = { showDatePicker = true },
                onClearDateTime = {
                    selectedDate = null
                    selectedTime = null
                }
            )

            Spacer(Modifier.height(8.dp))

            // ── Task list or empty state ─────────────────────────────────
            if (uiState.todos.isEmpty()) {
                EmptyState()
            } else {
                TaskList(
                    todos    = uiState.todos,
                    onToggle = onToggleTodo,
                    onDelete = onDeleteTodo
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Top App Bar — dynamic search + sort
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
    totalCount: Int,
    completedCount: Int
) {
    if (isSearchActive) {
        // ── Search mode ──────────────────────────────────────────────────
        TopAppBar(
            navigationIcon = {
                IconButton(onClick = onToggleSearch) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Close search")
                }
            },
            title = {
                TextField(
                    value         = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder   = { Text("Search tasks\u2026") },
                    singleLine    = true,
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor   = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor   = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            actions = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            }
        )
    } else {
        // ── Normal mode ──────────────────────────────────────────────────
        TopAppBar(
            title = {
                Column {
                    Text("Tasks", style = MaterialTheme.typography.titleLarge)
                    if (totalCount > 0) {
                        Text(
                            "$completedCount of $totalCount completed",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            },
            actions = {
                IconButton(onClick = onToggleSearch) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }

                // Sort dropdown
                Box {
                    var showSort by remember { mutableStateOf(false) }
                    IconButton(onClick = { showSort = true }) {
                        Icon(Icons.Default.SwapVert, contentDescription = "Sort")
                    }
                    DropdownMenu(
                        expanded         = showSort,
                        onDismissRequest = { showSort = false }
                    ) {
                        TaskSortOrder.entries.forEach { sort ->
                            DropdownMenuItem(
                                text = { Text(sort.displayName) },
                                onClick = {
                                    onSortSelect(sort)
                                    showSort = false
                                },
                                leadingIcon = if (sort == selectedSort) {
                                    {
                                        Icon(
                                            Icons.Default.Check, null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else null
                            )
                        }
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor    = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Time picker dialog (Material 3 — no built-in dialog wrapper)
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val state = rememberTimePickerState()
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
                Text("OK")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    // Skip time selection — keep date only
                    onDismiss()
                }) { Text("Skip") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
        title = { Text("Select Time") },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = state)
            }
        }
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Filter chips row
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun FilterChipsRow(
    selectedFilter: TaskFilter,
    onFilterSelect: (TaskFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TaskFilter.entries.forEach { filter ->
            FilterChip(
                selected = filter == selectedFilter,
                onClick  = { onFilterSelect(filter) },
                label    = { Text(filter.displayName) },
                leadingIcon = if (filter == selectedFilter) {
                    {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Task input section with date+time, expandable options
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun TaskInputSection(
    value: String,
    onValueChange: (String) -> Unit,
    onAddClick: (category: String, priority: Int, tags: List<String>) -> Unit,
    combinedDueDateTime: Long?,
    hasTime: Boolean,
    onDateTimeClick: () -> Unit,
    onClearDateTime: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(TaskCategory.GENERAL) }
    var selectedPriority by remember { mutableStateOf(TaskPriority.NONE) }
    var tagsText by remember { mutableStateOf("") }
    var showOptions by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ── Main input row ───────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value           = value,
                    onValueChange   = onValueChange,
                    modifier        = Modifier.weight(1f),
                    label           = { Text("New task\u2026") },
                    singleLine      = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (value.isNotBlank()) {
                            val tags = tagsText.split(",")
                                .map { it.trim() }.filter { it.isNotEmpty() }
                            onAddClick(selectedCategory.name, selectedPriority.level, tags)
                            selectedCategory = TaskCategory.GENERAL
                            selectedPriority = TaskPriority.NONE
                            tagsText = ""
                            showOptions = false
                        }
                    }),
                    trailingIcon = {
                        IconButton(onClick = onDateTimeClick) {
                            Icon(
                                imageVector        = Icons.Default.Event,
                                contentDescription = "Select due date & time",
                                tint = if (combinedDueDateTime != null)
                                    MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )

                // Options toggle
                IconButton(onClick = { showOptions = !showOptions }) {
                    Icon(
                        imageVector = if (showOptions) Icons.Outlined.ExpandLess
                                      else Icons.Outlined.ExpandMore,
                        contentDescription = "Task options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Add button
                FilledIconButton(
                    onClick = {
                        val tags = tagsText.split(",")
                            .map { it.trim() }.filter { it.isNotEmpty() }
                        onAddClick(selectedCategory.name, selectedPriority.level, tags)
                        selectedCategory = TaskCategory.GENERAL
                        selectedPriority = TaskPriority.NONE
                        tagsText = ""
                        showOptions = false
                    },
                    enabled = value.isNotBlank()
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add task")
                }
            }

            // ── Due date/time label ──────────────────────────────────────
            if (combinedDueDateTime != null) {
                val dateFormatter = remember {
                    SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                }
                val timeFormatter = remember {
                    SimpleDateFormat("h:mm a", Locale.getDefault())
                }
                val displayText = if (hasTime) {
                    "${dateFormatter.format(Date(combinedDueDateTime))} \u2022 ${
                        timeFormatter.format(Date(combinedDueDateTime))
                    }"
                } else {
                    dateFormatter.format(Date(combinedDueDateTime))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text  = displayText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = onClearDateTime,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Clear date",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ── Expandable options ───────────────────────────────────────
            AnimatedVisibility(
                visible = showOptions,
                enter   = fadeIn(tween(200)) + expandVertically(tween(200)),
                exit    = fadeOut(tween(150)) + shrinkVertically(tween(150))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Category selector
                    CategorySelector(
                        selected = selectedCategory,
                        onSelect = { selectedCategory = it }
                    )

                    // Priority selector
                    PrioritySelector(
                        selected = selectedPriority,
                        onSelect = { selectedPriority = it }
                    )

                    // Tags input
                    OutlinedTextField(
                        value         = tagsText,
                        onValueChange = { tagsText = it },
                        modifier      = Modifier.fillMaxWidth(),
                        label         = { Text("Tags (comma-separated)") },
                        placeholder   = { Text("e.g. urgent, weekly") },
                        singleLine    = true,
                        leadingIcon   = {
                            Icon(
                                Icons.Default.Label,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategorySelector(
    selected: TaskCategory,
    onSelect: (TaskCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Default.Category,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(6.dp))
        Text(
            "Category:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            AssistChip(
                onClick  = { expanded = true },
                label    = { Text(selected.displayName) },
                modifier = Modifier.menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                TaskCategory.entries.forEach { category ->
                    DropdownMenuItem(
                        text    = { Text(category.displayName) },
                        onClick = { onSelect(category); expanded = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun PrioritySelector(
    selected: TaskPriority,
    onSelect: (TaskPriority) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Default.Flag,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(6.dp))
        Text(
            "Priority:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        TaskPriority.entries.forEach { priority ->
            FilterChip(
                selected = priority == selected,
                onClick  = { onSelect(priority) },
                label    = { Text(priority.displayName) },
                colors   = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = priorityColor(priority).copy(alpha = 0.2f),
                    selectedLabelColor     = priorityColor(priority)
                ),
                modifier = Modifier.padding(end = 4.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Scrollable task list
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun TaskList(
    todos: List<Todo>,
    onToggle: (Todo) -> Unit,
    onDelete: (Todo) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding      = PaddingValues(vertical = 8.dp)
    ) {
        items(items = todos, key = { it.id }) { todo ->
            AnimatedVisibility(
                visible = true,
                enter   = fadeIn(tween(200)) + slideInVertically(tween(200)) { -it / 2 },
                exit    = fadeOut(tween(150))
            ) {
                TodoItem(todo = todo, onToggle = onToggle, onDelete = onDelete)
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Individual task card — enhanced with category, priority, tags
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun TodoItem(
    todo: Todo,
    onToggle: (Todo) -> Unit,
    onDelete: (Todo) -> Unit
) {
    val priority = TaskPriority.fromLevel(todo.priority)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(
            containerColor = if (todo.isCompleted)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            // ── Checkbox ─────────────────────────────────────────────────
            Checkbox(
                checked         = todo.isCompleted,
                onCheckedChange = { onToggle(todo) }
            )

            // ── Content ──────────────────────────────────────────────────
            Column(modifier = Modifier.weight(1f)) {
                // Title
                Text(
                    text  = todo.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (todo.isCompleted) TextDecoration.LineThrough
                                         else TextDecoration.None,
                        color = if (todo.isCompleted)
                            MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                // ── Metadata: category badge + priority ──────────────────
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    SuggestionChip(
                        onClick = {},
                        label   = {
                            Text(todo.category, style = MaterialTheme.typography.labelSmall)
                        },
                        icon = {
                            Icon(
                                Icons.Default.Category,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        modifier = Modifier.height(24.dp)
                    )

                    if (priority != TaskPriority.NONE) {
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(priorityColor(priority))
                            )
                            Text(
                                priority.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = priorityColor(priority)
                            )
                        }
                    }
                }

                // ── Due date + time ──────────────────────────────────────
                if (todo.dueDate != null) {
                    val dateFormatter = remember {
                        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    }
                    val timeFormatter = remember {
                        SimpleDateFormat("h:mm a", Locale.getDefault())
                    }
                    val cal = remember(todo.dueDate) {
                        Calendar.getInstance().apply { timeInMillis = todo.dueDate }
                    }
                    val hasTime = cal.get(Calendar.HOUR_OF_DAY) != 0 ||
                                  cal.get(Calendar.MINUTE) != 0
                    val dateStr = dateFormatter.format(Date(todo.dueDate))
                    val displayStr = if (hasTime)
                        "$dateStr \u2022 ${timeFormatter.format(Date(todo.dueDate))}"
                    else dateStr

                    val isOverdue = !todo.isCompleted &&
                                    todo.dueDate < System.currentTimeMillis()

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isOverdue) Icons.Default.Warning
                                          else Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (isOverdue) MaterialTheme.colorScheme.error
                                   else if (todo.isCompleted)
                                       MaterialTheme.colorScheme.onSurfaceVariant
                                   else MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text       = displayStr,
                            style      = MaterialTheme.typography.labelSmall,
                            color      = if (isOverdue) MaterialTheme.colorScheme.error
                                         else if (todo.isCompleted)
                                             MaterialTheme.colorScheme.onSurfaceVariant
                                         else MaterialTheme.colorScheme.secondary,
                            fontWeight = if (isOverdue) FontWeight.Bold
                                         else FontWeight.Medium
                        )
                    }
                }

                // ── Tags ─────────────────────────────────────────────────
                if (todo.tags.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        todo.tags.take(5).forEach { tag ->
                            Text(
                                text  = "#$tag",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.tertiaryContainer
                                            .copy(alpha = 0.4f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                        if (todo.tags.size > 5) {
                            Text(
                                "+${todo.tags.size - 5}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // ── Delete button ────────────────────────────────────────────
            IconButton(onClick = { onDelete(todo) }) {
                Icon(
                    imageVector        = Icons.Default.Delete,
                    contentDescription = "Delete task",
                    tint               = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Empty state — Material icons instead of emojis
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun EmptyState() {
    Box(
        modifier         = Modifier
            .fillMaxWidth()
            .padding(top = 64.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
            Text(
                text  = "All clear!",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text  = "Add a task above to get started.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Helpers
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun priorityColor(priority: TaskPriority): Color = when (priority) {
    TaskPriority.HIGH   -> MaterialTheme.colorScheme.error
    TaskPriority.MEDIUM -> Color(0xFFFFA000)
    TaskPriority.LOW    -> Color(0xFF4CAF50)
    TaskPriority.NONE   -> MaterialTheme.colorScheme.onSurfaceVariant
}

// ─────────────────────────────────────────────────────────────────────────────
// Previews
// ─────────────────────────────────────────────────────────────────────────────

@Preview(showBackground = true, name = "Full Screen - Tasks")
@Composable
fun TodoScreenPreview() {
    val sampleTodos = listOf(
        Todo(
            id = 1, title = "Buy groceries", isCompleted = false,
            dueDate = System.currentTimeMillis() + 86400000,
            category = "Shopping", priority = 2, tags = listOf("food", "weekly")
        ),
        Todo(
            id = 2, title = "Call mom", isCompleted = true,
            dueDate = System.currentTimeMillis() + 172800000,
            category = "Personal", priority = 1
        ),
        Todo(
            id = 3, title = "Finish project report", isCompleted = false,
            category = "Work", priority = 3, tags = listOf("urgent")
        ),
        Todo(id = 4, title = "Go for a run", isCompleted = false, category = "Health")
    )
    TodoAppTheme {
        TodoScreenContent(
            uiState = TodoUiState(
                todos = sampleTodos, totalCount = 4, completedCount = 1
            ),
            onAddTodo      = { _, _, _, _, _ -> },
            onToggleTodo   = {},
            onDeleteTodo   = {},
            onFilterSelect = {},
            onSortSelect   = {},
            onSearchQuery  = {},
            onUndo         = {},
            onClearUndo    = {}
        )
    }
}

@Preview(showBackground = true, name = "Full Screen - Empty")
@Composable
fun TodoScreenEmptyPreview() {
    TodoAppTheme {
        TodoScreenContent(
            uiState        = TodoUiState(),
            onAddTodo      = { _, _, _, _, _ -> },
            onToggleTodo   = {},
            onDeleteTodo   = {},
            onFilterSelect = {},
            onSortSelect   = {},
            onSearchQuery  = {},
            onUndo         = {},
            onClearUndo    = {}
        )
    }
}

@Preview(showBackground = true, name = "Empty State")
@Composable
fun EmptyStatePreview() {
    TodoAppTheme { EmptyState() }
}
