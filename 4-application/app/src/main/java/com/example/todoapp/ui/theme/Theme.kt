package com.example.todoapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ─────────────────────────────────────────────────────────────────────────────
// Observable theme state — survives recomposition, held by Activity
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Mutable, observable theme configuration.
 */
class AppThemeState(
    initialPresetIndex: Int = -1,
    initialUseDynamicColor: Boolean = true,
    private val onThemeChanged: (Int, Boolean) -> Unit = { _, _ -> }
) {
    var selectedPresetIndex by mutableIntStateOf(initialPresetIndex)
    var useDynamicColor by mutableStateOf(initialUseDynamicColor)

    val currentPreset: ThemePreset?
        get() = if (useDynamicColor || selectedPresetIndex < 0) null
                else ThemePresets.getOrNull(selectedPresetIndex)

    fun applyPreset(index: Int) {
        selectedPresetIndex = index
        useDynamicColor = false
        onThemeChanged(selectedPresetIndex, useDynamicColor)
    }

    fun applyDynamic() {
        useDynamicColor = true
        selectedPresetIndex = -1
        onThemeChanged(selectedPresetIndex, useDynamicColor)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Root theme composable
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun TodoAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeState: AppThemeState = AppThemeState(),
    content: @Composable () -> Unit
) {
    val preset = themeState.currentPreset

    val colorScheme = when {
        // 1️⃣ User chose a custom preset
        preset != null -> {
            if (darkTheme) {
                val base = Color(0xFF121212)
                darkColorScheme(
                    primary   = preset.primaryDark,
                    secondary = preset.secondaryDark,
                    tertiary  = preset.tertiaryDark,
                    background = preset.primaryDark.copy(alpha = 0.08f).compositeOver(base),
                    surface = preset.primaryDark.copy(alpha = 0.12f).compositeOver(base),
                    surfaceVariant = preset.primaryDark.copy(alpha = 0.16f).compositeOver(base)
                )
            } else {
                val base = Color.White
                lightColorScheme(
                    primary   = preset.primary,
                    secondary = preset.secondary,
                    tertiary  = preset.tertiary,
                    background = preset.primary.copy(alpha = 0.05f).compositeOver(base),
                    surface = preset.primary.copy(alpha = 0.08f).compositeOver(base),
                    surfaceVariant = preset.primary.copy(alpha = 0.12f).compositeOver(base)
                )
            }
        }
        // 2️⃣ Dynamic colour (Material You)
        themeState.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        // 3️⃣ Static fallback
        darkTheme -> {
            val base = Color(0xFF121212)
            darkColorScheme(
                primary = Purple80,
                secondary = PurpleGrey80,
                tertiary = Pink80,
                background = Purple80.copy(alpha = 0.08f).compositeOver(base),
                surface = Purple80.copy(alpha = 0.12f).compositeOver(base)
            )
        }
        else -> {
            val base = Color.White
            lightColorScheme(
                primary = Purple40,
                secondary = PurpleGrey40,
                tertiary = Pink40,
                background = Purple40.copy(alpha = 0.05f).compositeOver(base),
                surface = Purple40.copy(alpha = 0.08f).compositeOver(base)
            )
        }
    }

    // Synchronise the status-bar colour with the theme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat
                .getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
