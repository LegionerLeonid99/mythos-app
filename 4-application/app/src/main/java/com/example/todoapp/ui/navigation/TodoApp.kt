package com.example.todoapp.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.todoapp.ui.screens.ColorCustomizationSheet
import com.example.todoapp.ui.screens.PomodoroScreen
import com.example.todoapp.ui.screens.TodoScreen
import com.example.todoapp.ui.theme.AppThemeState
import com.example.todoapp.viewmodel.PomodoroViewModel
import com.example.todoapp.viewmodel.TodoViewModel

// ─────────────────────────────────────────────────────────────────────────────
// Navigation destinations
// ─────────────────────────────────────────────────────────────────────────────

private sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Tasks    : Screen("tasks", "Tasks", Icons.Default.CheckCircle)
    data object Pomodoro : Screen("pomodoro", "Pomodoro", Icons.Default.Timer)
}

private val screens = listOf(Screen.Tasks, Screen.Pomodoro)

// ─────────────────────────────────────────────────────────────────────────────
// App shell — bottom navigation + NavHost + colour customisation
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Root composable that hosts the [NavigationBar] and routes between
 * the Tasks screen and the Pomodoro timer screen.
 *
 * A Palette icon in the bottom bar opens the colour customisation
 * bottom sheet, which writes directly to the [AppThemeState].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp(
    todoViewModel: TodoViewModel,
    pomodoroViewModel: PomodoroViewModel,
    themeState: AppThemeState
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val allTasks by todoViewModel.allTasks.collectAsState()
    var showColorSheet by remember { mutableStateOf(false) }

    // Colour customisation bottom sheet
    if (showColorSheet) {
        ColorCustomizationSheet(
            themeState = themeState,
            onDismiss  = { showColorSheet = false }
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                screens.forEach { screen ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy
                            ?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) }
                    )
                }
                // Color customization button in navigation bar
                NavigationBarItem(
                    selected = false,
                    onClick  = { showColorSheet = true },
                    icon     = { Icon(Icons.Default.Palette, contentDescription = "Theme") },
                    label    = { Text("Theme") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = Screen.Tasks.route,
            modifier         = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Tasks.route) {
                TodoScreen(viewModel = todoViewModel)
            }
            composable(Screen.Pomodoro.route) {
                PomodoroScreen(
                    viewModel      = pomodoroViewModel,
                    availableTasks = allTasks,
                    todoViewModel  = todoViewModel
                )
            }
        }
    }
}
