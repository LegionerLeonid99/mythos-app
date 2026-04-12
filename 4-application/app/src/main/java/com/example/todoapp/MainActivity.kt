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
import com.example.todoapp.ui.screens.TodoScreen
import com.example.todoapp.ui.theme.TodoAppTheme
import com.example.todoapp.viewmodel.TodoViewModel
import com.example.todoapp.viewmodel.TodoViewModelFactory

/**
 * Single Activity — the entry point of the app.
 *
 * Responsibility is minimal: wire up the dependency graph and hand
 * control to Compose.
 *
 * In a larger app you would use Hilt/Koin to handle injection automatically.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge-to-edge display (status/nav bars rendered behind the app)
        enableEdgeToEdge()

        // ── Manual DI ────────────────────────────────────────────────────
        val database          = TodoDatabase.getDatabase(applicationContext)
        val remoteDataSource  = FirebaseTaskDataSource()    // stub until Firebase is configured
        val repository        = TodoRepository(database.todoDao(), remoteDataSource)
        val reminderScheduler = WorkManagerReminderScheduler(applicationContext)
        val factory           = TodoViewModelFactory(repository, reminderScheduler)
        val viewModel         = ViewModelProvider(this, factory)[TodoViewModel::class.java]

        setContent {
            TodoAppTheme {
                TodoScreen(viewModel = viewModel)
            }
        }
    }
}
