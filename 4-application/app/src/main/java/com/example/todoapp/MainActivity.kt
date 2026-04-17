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
import androidx.lifecycle.lifecycleScope
import com.example.todoapp.data.TodoDatabase
import com.example.todoapp.data.notification.PomodoroNotificationManager
import com.example.todoapp.data.notification.TaskNotificationManager
import com.example.todoapp.data.notification.WorkManagerReminderScheduler
import com.example.todoapp.data.preferences.PomodoroPreferences
import com.example.todoapp.data.preferences.ThemePreferences
import com.example.todoapp.data.preferences.TodoPreferences
import com.example.todoapp.repository.TodoRepository
import com.example.todoapp.ui.navigation.TodoApp
import com.example.todoapp.ui.theme.AppThemeState
import com.example.todoapp.ui.theme.TodoAppTheme
import com.example.todoapp.viewmodel.PomodoroViewModel
import com.example.todoapp.viewmodel.PomodoroViewModelFactory
import com.example.todoapp.viewmodel.TodoViewModel
import com.example.todoapp.viewmodel.TodoViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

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
        val repository        = TodoRepository(database.todoDao())
        
        // Task Reminders & Completion
        val reminderScheduler = WorkManagerReminderScheduler(applicationContext)
        val taskNotificationManager = TaskNotificationManager(applicationContext)
        val todoPreferences = TodoPreferences(applicationContext)
        val todoFactory       = TodoViewModelFactory(repository, reminderScheduler, taskNotificationManager, todoPreferences)
        val todoViewModel     = ViewModelProvider(this, todoFactory)[TodoViewModel::class.java]

        // Pomodoro Timer
        val pomodoroPreferences         = PomodoroPreferences(applicationContext)
        val pomodoroNotificationManager = PomodoroNotificationManager(applicationContext)
        val pomodoroFactory             = PomodoroViewModelFactory(pomodoroPreferences, pomodoroNotificationManager)
        val pomodoroViewModel          = ViewModelProvider(this, pomodoroFactory)[PomodoroViewModel::class.java]

        // Theme preferences and state
        val themePreferences = ThemePreferences(applicationContext)
        val initialThemeSettings = runBlocking { themePreferences.themeSettingsFlow.first() }
        val themeState = AppThemeState(
            initialPresetIndex = initialThemeSettings.selectedPresetIndex,
            initialUseDynamicColor = initialThemeSettings.useDynamicColor,
            onThemeChanged = { index, useDynamic ->
                lifecycleScope.launch {
                    themePreferences.saveThemeSettings(index, useDynamic)
                }
            }
        )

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
