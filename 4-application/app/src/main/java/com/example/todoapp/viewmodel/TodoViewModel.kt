package com.example.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.Todo
import com.example.todoapp.data.notification.ReminderScheduler
import com.example.todoapp.domain.model.TaskFilter
import com.example.todoapp.domain.model.TaskSortOrder
import com.example.todoapp.domain.repository.TaskRepository
import com.example.todoapp.domain.usecase.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────────────────────────────────────
// Immutable UI State — single object observed by the Compose screen
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Represents the complete, immutable state of the Todo screen.
 * Compose re-composes only when this object changes reference.
 */
data class TodoUiState(
    val todos: List<Todo> = emptyList(),
    val filter: TaskFilter = TaskFilter.ALL,
    val sortOrder: TaskSortOrder = TaskSortOrder.BY_CREATION_DATE,
    val searchQuery: String = "",
    val undoAction: UndoAction? = null,
    val totalCount: Int = 0,
    val completedCount: Int = 0
)

/**
 * Sealed hierarchy for undo-able actions.
 * The ViewModel holds one pending action at a time;
 * the UI shows a Snackbar when this is non-null.
 */
sealed class UndoAction(val message: String) {
    data class Delete(val todo: Todo) : UndoAction("Task deleted")
    data class Toggle(val originalTodo: Todo) : UndoAction(
        if (!originalTodo.isCompleted) "Task completed" else "Task reopened"
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

/**
 * ViewModel for the TodoScreen.
 *
 * All business logic is delegated to single-purpose [UseCases].
 * The ViewModel's job is to:
 *   1. Hold user-controlled state (filter, sort, search)
 *   2. Combine that with the DB stream into a single [TodoUiState]
 *   3. Dispatch user intents to the appropriate use case
 *   4. Manage temporary undo state
 */
class TodoViewModel(private val useCases: TodoUseCases) : ViewModel() {

    // ── Reactive sources ─────────────────────────────────────────────────

    /** Raw task list from Room — re-emits whenever the table changes. */
    private val _allTodos: StateFlow<List<Todo>> = useCases.getTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    /** Unfiltered task list — used by the Pomodoro screen for task selection. */
    val allTasks: StateFlow<List<Todo>> get() = _allTodos

    private val _filter = MutableStateFlow(TaskFilter.ALL)
    private val _sortOrder = MutableStateFlow(TaskSortOrder.BY_CREATION_DATE)
    private val _searchQuery = MutableStateFlow("")
    private val _undoAction = MutableStateFlow<UndoAction?>(null)

    // ── Combined UI state ────────────────────────────────────────────────

    /**
     * The canonical UI state.  Five flows are combined so that any single
     * change (new DB emit, filter tap, sort change, search keystroke, undo)
     * triggers a single recomposition with a consistent snapshot.
     */
    val uiState: StateFlow<TodoUiState> = combine(
        _allTodos, _filter, _sortOrder, _searchQuery, _undoAction
    ) { todos, filter, sort, query, undo ->
        val searched = useCases.searchTasks(todos, query)
        val filtered = useCases.filterTasks(searched, filter)
        val sorted   = useCases.sortTasks(filtered, sort)
        TodoUiState(
            todos          = sorted,
            filter         = filter,
            sortOrder      = sort,
            searchQuery    = query,
            undoAction     = undo,
            totalCount     = todos.size,
            completedCount = todos.count { it.isCompleted }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodoUiState()
    )

    // ── User intents ─────────────────────────────────────────────────────

    fun setFilter(filter: TaskFilter) { _filter.value = filter }
    fun setSortOrder(order: TaskSortOrder) { _sortOrder.value = order }
    fun setSearchQuery(query: String) { _searchQuery.value = query }

    /**
     * Add a new task with optional metadata.
     * Schedules a reminder if a due date is provided.
     */
    fun addTodo(
        title: String,
        dueDate: Long? = null,
        category: String = "General",
        priority: Int = 0,
        tags: List<String> = emptyList()
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val todo = Todo(
                title    = title.trim(),
                dueDate  = dueDate,
                category = category,
                priority = priority,
                tags     = tags
            )
            useCases.addTask(todo)
            if (dueDate != null) {
                useCases.scheduleReminder(todo)
            }
        }
    }

    /** Toggle completion and prepare undo state. */
    fun toggleTodo(todo: Todo) {
        viewModelScope.launch {
            val original = todo.copy()          // snapshot for undo
            useCases.toggleTask(todo)
            _undoAction.value = UndoAction.Toggle(original)
        }
    }

    /** Delete a task and prepare undo state. */
    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            useCases.deleteTask(todo)
            useCases.scheduleReminder.cancel(todo.id)
            _undoAction.value = UndoAction.Delete(todo)
        }
    }

    /** Re-apply the inverse of the last undoable action. */
    fun undoLastAction() {
        val action = _undoAction.value ?: return
        viewModelScope.launch {
            when (action) {
                is UndoAction.Delete -> {
                    // Re-insert the deleted task (same ID via REPLACE strategy)
                    useCases.addTask(action.todo)
                    // Re-schedule reminder if applicable
                    if (action.todo.dueDate != null) {
                        useCases.scheduleReminder(action.todo)
                    }
                }
                is UndoAction.Toggle -> {
                    // Revert to original completion state
                    useCases.updateTask(action.originalTodo)
                }
            }
            _undoAction.value = null
        }
    }

    /** Called when the Snackbar is dismissed without the user tapping Undo. */
    fun clearUndoAction() {
        _undoAction.value = null
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Factory — manual DI (replace with Hilt/Koin in production)
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Creates [TodoViewModel] by assembling all [TodoUseCases] from the
 * given [TaskRepository] and [ReminderScheduler].
 */
class TodoViewModelFactory(
    private val repository: TaskRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TodoViewModel::class.java)) {
            val useCases = TodoUseCases(
                getTasks         = GetTasksUseCase(repository),
                addTask          = AddTaskUseCase(repository),
                updateTask       = UpdateTaskUseCase(repository),
                deleteTask       = DeleteTaskUseCase(repository),
                toggleTask       = ToggleTaskUseCase(repository),
                filterTasks      = FilterTasksUseCase(),
                sortTasks        = SortTasksUseCase(),
                searchTasks      = SearchTasksUseCase(),
                scheduleReminder = ScheduleTaskReminderUseCase(reminderScheduler)
            )
            return TodoViewModel(useCases) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
