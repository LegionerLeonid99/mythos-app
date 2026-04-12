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

/**
 * The single screen of the app.
 *
 * Collects [TodoViewModel.uiState] as Compose state so the UI re-composes
 * automatically whenever the combined state changes.
 */
@Composable
fun TodoScreen(viewModel: TodoViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    TodoScreenContent(
        uiState       = uiState,
        onAddTodo     = { title, dueDate, category, priority, tags ->
            viewModel.addTodo(title, dueDate, category, priority, tags)
        },
        onToggleTodo  = { viewModel.toggleTodo(it) },
        onDeleteTodo  = { viewModel.deleteTodo(it) },
        onFilterSelect = { viewModel.setFilter(it) },
        onSortSelect   = { viewModel.setSortOrder(it) },
        onSearchQuery  = { viewModel.setSearchQuery(it) },
        onUndo         = { viewModel.undoLastAction() },
        onClearUndo    = { viewModel.clearUndoAction() }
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
    var showDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()
    val snackbarHostState = remember { SnackbarHostState() }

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
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My To-Do List") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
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

            // ── Search bar ───────────────────────────────────────────────
            SearchBar(
                query         = uiState.searchQuery,
                onQueryChange = onSearchQuery
            )

            Spacer(Modifier.height(8.dp))

            // ── Filter & sort controls ───────────────────────────────────
            FilterSortBar(
                selectedFilter = uiState.filter,
                onFilterSelect = onFilterSelect,
                selectedSort   = uiState.sortOrder,
                onSortSelect   = onSortSelect
            )

            Spacer(Modifier.height(8.dp))

            // ── Input section ────────────────────────────────────────────
            TaskInputSection(
                value         = inputText,
                onValueChange = { inputText = it },
                onAddClick    = { category, priority, tags ->
                    onAddTodo(inputText, selectedDate, category, priority, tags)
                    inputText = ""
                    selectedDate = null
                },
                selectedDate  = selectedDate,
                onDateClick   = { showDatePicker = true }
            )

            Spacer(Modifier.height(8.dp))

            // ── Progress summary ─────────────────────────────────────────
            if (uiState.totalCount > 0) {
                Text(
                    text     = "${uiState.completedCount} / ${uiState.totalCount} completed",
                    style    = MaterialTheme.typography.bodySmall,
                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                HorizontalDivider()
                Spacer(Modifier.height(4.dp))
            }

            // ── List or empty state ──────────────────────────────────────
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
// Search bar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value         = query,
        onValueChange = onQueryChange,
        modifier      = modifier.fillMaxWidth(),
        placeholder   = { Text("Search tasks…") },
        leadingIcon   = { Icon(Icons.Default.Search, contentDescription = "Search") },
        trailingIcon  = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                }
            }
        },
        singleLine = true,
        shape      = RoundedCornerShape(12.dp)
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Filter chips + sort dropdown
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSortBar(
    selectedFilter: TaskFilter,
    onFilterSelect: (TaskFilter) -> Unit,
    selectedSort: TaskSortOrder,
    onSortSelect: (TaskSortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // ── Filter chips ─────────────────────────────────────────────────
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TaskFilter.entries.forEach { filter ->
                FilterChip(
                    selected = filter == selectedFilter,
                    onClick  = { onFilterSelect(filter) },
                    label    = { Text(filter.displayName) },
                    leadingIcon = if (filter == selectedFilter) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null
                )
            }
        }

        // ── Sort dropdown ────────────────────────────────────────────────
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.List,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(4.dp))
            Text(
                "Sort:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(8.dp))

            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded         = expanded,
                onExpandedChange = { expanded = it }
            ) {
                AssistChip(
                    onClick  = { expanded = true },
                    label    = { Text(selectedSort.displayName) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    modifier = Modifier.menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded         = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    TaskSortOrder.entries.forEach { sort ->
                        DropdownMenuItem(
                            text    = { 
                                Text(
                                    text  = sort.displayName,
                                    style = MaterialTheme.typography.bodyLarge
                                ) 
                            },
                            onClick = {
                                onSortSelect(sort)
                                expanded = false
                            },
                            leadingIcon = if (sort == selectedSort) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Task input section with expandable options (category, priority, tags)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun TaskInputSection(
    value: String,
    onValueChange: (String) -> Unit,
    onAddClick: (category: String, priority: Int, tags: List<String>) -> Unit,
    selectedDate: Long?,
    onDateClick: () -> Unit,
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value           = value,
                    onValueChange   = onValueChange,
                    modifier        = Modifier.weight(1f),
                    label           = { Text("New task…") },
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
                        IconButton(onClick = onDateClick) {
                            Icon(
                                imageVector        = Icons.Default.DateRange,
                                contentDescription = "Select due date",
                                tint = if (selectedDate != null) MaterialTheme.colorScheme.primary
                                       else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )

                // More options toggle
                IconButton(onClick = { showOptions = !showOptions }) {
                    Icon(
                        imageVector = if (showOptions) Icons.Default.KeyboardArrowUp
                                      else Icons.Default.KeyboardArrowDown,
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

            // ── Due date label ───────────────────────────────────────────
            if (selectedDate != null) {
                val formatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
                Text(
                    text     = "📅 Due: ${formatter.format(Date(selectedDate))}",
                    style    = MaterialTheme.typography.labelMedium,
                    color    = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 4.dp)
                )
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
                        selected  = selectedCategory,
                        onSelect  = { selectedCategory = it }
                    )

                    // Priority selector
                    PrioritySelector(
                        selected  = selectedPriority,
                        onSelect  = { selectedPriority = it }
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
                            Icon(Icons.Default.Star, contentDescription = null,
                                modifier = Modifier.size(18.dp))
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorySelector(
    selected: TaskCategory,
    onSelect: (TaskCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier          = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "Category:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        ExposedDropdownMenuBox(
            expanded         = expanded,
            onExpandedChange = { expanded = it }
        ) {
            AssistChip(
                onClick  = { expanded = true },
                label    = { Text(selected.displayName) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                modifier = Modifier.menuAnchor()
            )
            ExposedDropdownMenu(
                expanded         = expanded,
                onDismissRequest = { expanded = false }
            ) {
                TaskCategory.entries.forEach { category ->
                    DropdownMenuItem(
                        text    = { 
                            Text(
                                text  = category.displayName,
                                style = MaterialTheme.typography.bodyLarge
                            ) 
                        },
                        onClick = {
                            onSelect(category)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PrioritySelector(
    selected: TaskPriority,
    onSelect: (TaskPriority) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier          = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "Priority:",
            style = MaterialTheme.typography.labelLarge,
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

/**
 * [LazyColumn] renders only the visible items, keeping memory usage low
 * regardless of how many tasks are stored.
 */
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
// Individual task card (enhanced with category, priority, tags)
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

            // ── Task content ─────────────────────────────────────────────
            Column(modifier = Modifier.weight(1f)) {
                // Title
                Text(
                    text  = todo.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (todo.isCompleted) TextDecoration.LineThrough
                                         else TextDecoration.None,
                        color = if (todo.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                                else MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                // ── Metadata row: category + priority ────────────────────
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    // Category badge
                    SuggestionChip(
                        onClick = {},
                        label   = {
                            Text(
                                todo.category,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.height(24.dp)
                    )

                    // Priority indicator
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

                // ── Due date ─────────────────────────────────────────────
                if (todo.dueDate != null) {
                    val formatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
                    val isOverdue = !todo.isCompleted && todo.dueDate < System.currentTimeMillis()
                    Text(
                        text       = "📅 ${formatter.format(Date(todo.dueDate))}",
                        style      = MaterialTheme.typography.labelSmall,
                        color      = if (isOverdue) MaterialTheme.colorScheme.error
                                     else if (todo.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                                     else MaterialTheme.colorScheme.secondary,
                        fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Medium
                    )
                }

                // ── Tags ─────────────────────────────────────────────────
                if (todo.tags.isNotEmpty()) {
                    Spacer(Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        todo.tags.take(5).forEach { tag ->
                            Text(
                                text     = "#$tag",
                                style    = MaterialTheme.typography.labelSmall,
                                color    = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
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
// Empty state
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("✅", style = MaterialTheme.typography.displayMedium)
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

/** Maps a [TaskPriority] to a tint colour used across all UI elements. */
@Composable
fun priorityColor(priority: TaskPriority): Color = when (priority) {
    TaskPriority.HIGH   -> MaterialTheme.colorScheme.error
    TaskPriority.MEDIUM -> Color(0xFFFFA000) // amber
    TaskPriority.LOW    -> Color(0xFF4CAF50) // green
    TaskPriority.NONE   -> MaterialTheme.colorScheme.onSurfaceVariant
}

// ─────────────────────────────────────────────────────────────────────────────
// Previews
// ─────────────────────────────────────────────────────────────────────────────

@Preview(showBackground = true, name = "Full Screen - Tasks")
@Composable
fun TodoScreenPreview() {
    val sampleTodos = listOf(
        Todo(id = 1, title = "Buy groceries", isCompleted = false,
            dueDate = System.currentTimeMillis() + 86400000,
            category = "Shopping", priority = 2, tags = listOf("food", "weekly")),
        Todo(id = 2, title = "Call mom", isCompleted = true,
            dueDate = System.currentTimeMillis() + 172800000,
            category = "Personal", priority = 1),
        Todo(id = 3, title = "Finish project report", isCompleted = false,
            category = "Work", priority = 3, tags = listOf("urgent")),
        Todo(id = 4, title = "Go for a run", isCompleted = false,
            category = "Health")
    )
    TodoAppTheme {
        TodoScreenContent(
            uiState       = TodoUiState(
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
            uiState       = TodoUiState(),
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

@Preview(showBackground = true, name = "Todo Item - Enhanced")
@Composable
fun TodoItemEnhancedPreview() {
    TodoAppTheme {
        TodoItem(
            todo = Todo(
                id = 1, title = "Complete Kotlin course",
                isCompleted = false,
                dueDate = System.currentTimeMillis() + 86400000,
                category = "Education", priority = 3,
                tags = listOf("learning", "kotlin", "android")
            ),
            onToggle = {},
            onDelete = {}
        )
    }
}

@Preview(showBackground = true, name = "Empty State")
@Composable
fun EmptyStatePreview() {
    TodoAppTheme {
        EmptyState()
    }
}
