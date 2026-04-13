package com.example.todoapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.todoapp.data.TodoDatabase
import com.example.todoapp.data.notification.PomodoroNotificationManager
import com.example.todoapp.data.notification.TaskNotificationManager
import com.example.todoapp.data.notification.WorkManagerReminderScheduler
import com.example.todoapp.data.remote.FirebaseTaskDataSource
import com.example.todoapp.repository.TodoRepository
import com.example.todoapp.ui.navigation.TodoApp
import com.example.todoapp.ui.theme.AppThemeState
import com.example.todoapp.ui.theme.TodoAppTheme
import com.example.todoapp.viewmodel.PomodoroViewModel
import com.example.todoapp.viewmodel.PomodoroViewModelFactory
import com.example.todoapp.viewmodel.TodoViewModel
import com.example.todoapp.viewmodel.TodoViewModelFactory

/**
 * Single Activity — the entry point of the app.
 */
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        askNotificationPermission()

        // ── Manual DI ────────────────────────────────────────────────────
        val database          = TodoDatabase.getDatabase(applicationContext)
        val remoteDataSource  = FirebaseTaskDataSource()
        val repository        = TodoRepository(database.todoDao(), remoteDataSource)
        
        // Task Reminders & Completion
        val reminderScheduler = WorkManagerReminderScheduler(applicationContext)
        val taskNotificationManager = TaskNotificationManager(applicationContext)
        val todoFactory       = TodoViewModelFactory(repository, reminderScheduler, taskNotificationManager)
        val todoViewModel     = ViewModelProvider(this, todoFactory)[TodoViewModel::class.java]

        // Pomodoro Timer
        val pomodoroNotificationManager = PomodoroNotificationManager(applicationContext)
        val pomodoroFactory             = PomodoroViewModelFactory(pomodoroNotificationManager)
        val pomodoroViewModel          = ViewModelProvider(this, pomodoroFactory)[PomodoroViewModel::class.java]

        // Theme state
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

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
