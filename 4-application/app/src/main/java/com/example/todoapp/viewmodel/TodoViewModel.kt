package com.example.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.Todo
import com.example.todoapp.data.notification.ReminderScheduler
import com.example.todoapp.data.notification.TaskNotificationManager
import com.example.todoapp.data.preferences.TodoPreferences
import com.example.todoapp.domain.model.TaskFilter
import com.example.todoapp.domain.model.TaskSortOrder
import com.example.todoapp.domain.repository.TaskRepository
import com.example.todoapp.domain.usecase.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

// ─────────────────────────────────────────────────────────────────────────────
// Immutable UI State — single object observed by the Compose screen
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Represents the complete, immutable state of the Todo screen.
 */
data class TodoUiState(
    val todos: List<Todo> = emptyList(),
    val filter: TaskFilter = TaskFilter.PENDING,
    val sortOrder: TaskSortOrder = TaskSortOrder.BY_CREATION_DATE,
    val searchQuery: String = "",
    val undoAction: UndoAction? = null,
    val totalCount: Int = 0,
    val completedCount: Int = 0,
    val overdueCount: Int = 0,
    val streakCount: Int = 0,
    val completedDates: Set<Long> = emptySet(),
    val showTags: Boolean = true,
    val focusedTaskId: Long? = null
)

/**
 * Sealed hierarchy for undo-able actions.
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

class TodoViewModel(
    private val useCases: TodoUseCases,
    private val notificationManager: TaskNotificationManager? = null,
    private val preferences: TodoPreferences? = null
) : ViewModel() {

    private val _allTodos: StateFlow<List<Todo>> = useCases.getTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val allTasks: StateFlow<List<Todo>> get() = _allTodos

    private val _filter = MutableStateFlow(TaskFilter.ALL)
    private val _sortOrder = MutableStateFlow(TaskSortOrder.BY_CREATION_DATE)
    private val _searchQuery = MutableStateFlow("")
    private val _undoAction = MutableStateFlow<UndoAction?>(null)
    private val _showTags = preferences?.showTagsFlow?.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = true
    ) ?: MutableStateFlow(true)

    private val _focusedTaskId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<TodoUiState> = combine(
        _allTodos, _filter, _sortOrder, _searchQuery, _undoAction, _showTags, _focusedTaskId
    ) { flows ->
        val todos = flows[0] as List<Todo>
        val filter = flows[1] as TaskFilter
        val sort = flows[2] as TaskSortOrder
        val query = flows[3] as String
        val undo = flows[4] as UndoAction?
        val showTags = flows[5] as Boolean
        val focusedId = flows[6] as Long?

        // Reactive Validation: Ensure the focused task exists in the master list.
        // We use 'any' to ensure it exists. If it's missing (e.g. deleted), we set it to null.
        val validatedFocusedId = if (todos.any { it.id.toLong() == focusedId }) focusedId else null

        val searched = useCases.searchTasks(todos, query)
        val filtered = useCases.filterTasks(searched, filter)
        val sorted   = useCases.sortTasks(filtered, sort)

        // For streak, we use ALL tasks (including deleted ones) to ensure deletion doesn't break history
        val completedAtDates = todos.filter { it.isCompleted && it.completedAt != null }
            .map { it.completedAt!! }
            .toSet()

        TodoUiState(
            todos          = sorted,
            filter         = filter,
            sortOrder      = sort,
            searchQuery    = query,
            undoAction     = undo,
            totalCount     = todos.count { !it.isDeleted },
            completedCount = todos.count { it.isCompleted && !it.isDeleted },
            overdueCount   = todos.count { !it.isCompleted && !it.isDeleted && it.dueDate != null && it.dueDate < System.currentTimeMillis() },
            streakCount    = calculateStreak(completedAtDates),
            completedDates = completedAtDates,
            showTags       = showTags,
            focusedTaskId  = validatedFocusedId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodoUiState()
    )
    
    fun setFilter(filter: TaskFilter) { _filter.value = filter }
    fun setSortOrder(order: TaskSortOrder) { _sortOrder.value = order }
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    
    fun onTaskFocused(id: Long?) { _focusedTaskId.value = id }
    fun toggleTagsVisibility() {
        val currentValue = _showTags.value
        viewModelScope.launch {
            preferences?.saveShowTags(!currentValue)
            if (_showTags is MutableStateFlow) {
                _showTags.value = !currentValue
            }
        }
    }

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

    fun toggleTodo(todo: Todo) {
        viewModelScope.launch {
            val updated = todo.copy(
                isCompleted = !todo.isCompleted,
                // crucial for streak backup!
                completedAt = if (!todo.isCompleted) System.currentTimeMillis() else null
            )
            useCases.updateTask(updated)
            if (updated.isCompleted) {
                notificationManager?.showTaskCompletedNotification(updated.title)
                // Re-calculate streak and notify if it increased
                val currentTodos = _allTodos.value
                val dates = currentTodos.filter { it.isCompleted && it.completedAt != null }
                    .map { it.completedAt!! }
                    .toSet()
                val newStreak = calculateStreak(dates)
                if (newStreak > calculateStreak(dates - (updated.completedAt ?: 0L))) {
                    notificationManager?.showStreakNotification(newStreak)
                }
            }
        }
    }

    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            if (todo.isDeleted) {
                // Permanent delete from trash
                useCases.deleteTask(todo)
                useCases.scheduleReminder.cancel(todo.id)
            } else {
                // Move to trash
                useCases.updateTask(todo.copy(isDeleted = true))
                _undoAction.value = UndoAction.Delete(todo)
            }
        }
    }

    fun undoLastAction() {
        val action = _undoAction.value ?: return
        viewModelScope.launch {
            when (action) {
                is UndoAction.Delete -> {
                    // Restore from "deleted" state if it was just moved to trash
                    useCases.updateTask(action.todo.copy(isDeleted = false))
                }
                is UndoAction.Toggle -> {
                    useCases.updateTask(action.originalTodo)
                }
            }
            _undoAction.value = null
        }
    }

    fun clearUndoAction() {
        _undoAction.value = null
    }
    

    fun updatePomodoroCounts(taskId: Int, completed: Long?, estimated: Long?) {
        viewModelScope.launch {
            val todo = _allTodos.value.find { it.id == taskId } ?: return@launch
            useCases.updateTask(todo.copy(
                completedPomodoros = completed ?: todo.completedPomodoros,
                estimatedPomodoros = estimated ?: todo.estimatedPomodoros
            ))
        }
    }

    fun incrementCompletedPomodoro(taskId: Int) {
        viewModelScope.launch {
            val todo = _allTodos.value.find { it.id == taskId } ?: return@launch
            val currentCompleted = todo.completedPomodoros ?: 0L
            useCases.updateTask(todo.copy(completedPomodoros = currentCompleted + 1))
        }
    }

    fun calculateStreak(completedAtDates: Set<Long>): Int {
        if (completedAtDates.isEmpty()) return 0
        
        val sortedDates = completedAtDates.map { 
            Calendar.getInstance().apply { 
                timeInMillis = it
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }.distinct().sortedDescending()

        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        var streak = 0
        var currentDay = today

        // If not completed today, check if completed yesterday to continue streak
        if (sortedDates.firstOrNull() != today) {
            val yesterday = today - 86400000L
            if (sortedDates.firstOrNull() == yesterday) {
                currentDay = yesterday
            } else {
                return 0
            }
        }

        for (date in sortedDates) {
            if (date == currentDay) {
                streak++
                currentDay -= 86400000L
            } else {
                break
            }
        }
        return streak
    }
}

class TodoViewModelFactory(
    private val repository: TaskRepository,
    private val reminderScheduler: ReminderScheduler,
    private val notificationManager: TaskNotificationManager? = null,
    private val preferences: TodoPreferences? = null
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
            return TodoViewModel(useCases, notificationManager, preferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
