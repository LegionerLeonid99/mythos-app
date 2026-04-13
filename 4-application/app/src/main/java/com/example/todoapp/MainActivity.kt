package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.todoapp.data.TodoDatabase
import com.example.todoapp.data.notification.WorkManagerReminderScheduler
import com.example.todoapp.data.remote.FirebaseTaskDataSource
import com.example.todoapp.repository.TodoRepository
import com.example.todoapp.ui.navigation.TodoApp
import com.example.todoapp.ui.theme.AppThemeState
import com.example.todoapp.ui.theme.TodoAppTheme
import com.example.todoapp.viewmodel.PomodoroViewModel
import com.example.todoapp.viewmodel.TodoViewModel
import com.example.todoapp.viewmodel.TodoViewModelFactory

/**
 * Single Activity — the entry point of the app.
 *
 * Hosts the [TodoApp] composable which manages bottom-navigation
 * between the Tasks screen, the Pomodoro timer screen, and the
 * colour customisation sheet.
 *
 * [AppThemeState] is held here so it survives configuration changes
 * (via Compose's `remember` in [setContent]) and is threaded into
 * both the theme wrapper and the navigation shell.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // ── Manual DI ────────────────────────────────────────────────────
        val database          = TodoDatabase.getDatabase(applicationContext)
        val remoteDataSource  = FirebaseTaskDataSource()
        val repository        = TodoRepository(database.todoDao(), remoteDataSource)
        val reminderScheduler = WorkManagerReminderScheduler(applicationContext)
        val factory           = TodoViewModelFactory(repository, reminderScheduler)

        val todoViewModel     = ViewModelProvider(this, factory)[TodoViewModel::class.java]
        val pomodoroViewModel = ViewModelProvider(this)[PomodoroViewModel::class.java]

        // Theme state — survives recomposition, held by the Activity lifecycle
        val themeState = AppThemeState()

        setContent {
            TodoAppTheme(themeState = themeState) {
                TodoApp(
                    todoViewModel     = todoViewModel,
                    pomodoroViewModel = pomodoroViewModel,
                    themeState        = themeState
                )
            }
        }
    }
}
