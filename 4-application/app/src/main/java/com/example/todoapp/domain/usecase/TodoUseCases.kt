package com.example.todoapp.domain.usecase

/**
 * Aggregates all use cases needed by the ViewModel into a single
 * dependency, keeping the ViewModel constructor clean.
 *
 * In a DI-powered project (Hilt / Koin) each use case would be
 * injected individually; this bundle is the manual-DI equivalent.
 */
data class TodoUseCases(
    val getTasks: GetTasksUseCase,
    val addTask: AddTaskUseCase,
    val updateTask: UpdateTaskUseCase,
    val deleteTask: DeleteTaskUseCase,
    val toggleTask: ToggleTaskUseCase,
    val filterTasks: FilterTasksUseCase,
    val sortTasks: SortTasksUseCase,
    val searchTasks: SearchTasksUseCase,
    val scheduleReminder: ScheduleTaskReminderUseCase
)
