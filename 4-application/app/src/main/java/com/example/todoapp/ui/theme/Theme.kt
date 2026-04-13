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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ─────────────────────────────────────────────────────────────────────────────
// Observable theme state — survives recomposition, held by Activity
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Mutable, observable theme configuration.
 *
 * Held in [MainActivity] and threaded through [TodoAppTheme].
 * When the user picks a new colour preset or toggles dynamic colour,
 * the whole tree recomposes automatically.
 */
class AppThemeState {
    /** Index into [ThemePresets]. -1 means "use system dynamic colour". */
    var selectedPresetIndex by mutableIntStateOf(-1)

    /** Whether to use Android 12+ dynamic colour (Material You). */
    var useDynamicColor by mutableStateOf(true)

    /** The currently active preset, or null when dynamic colour is on. */
    val currentPreset: ThemePreset?
        get() = if (useDynamicColor || selectedPresetIndex < 0) null
                else ThemePresets.getOrNull(selectedPresetIndex)

    /** Select a preset and disable dynamic colour. */
    fun applyPreset(index: Int) {
        selectedPresetIndex = index
        useDynamicColor = false
    }

    /** Switch back to system dynamic colour. */
    fun applyDynamic() {
        useDynamicColor = true
        selectedPresetIndex = -1
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Root theme composable
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Root theme composable for the app.
 *
 * - If [themeState] has a custom preset → builds a scheme from those colours.
 * - If dynamic colour is enabled and the device supports it → Material You.
 * - Otherwise → static purple/pink baseline.
 */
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
            if (darkTheme) darkColorScheme(
                primary   = preset.primaryDark,
                secondary = preset.secondaryDark,
                tertiary  = preset.tertiaryDark
            ) else lightColorScheme(
                primary   = preset.primary,
                secondary = preset.secondary,
                tertiary  = preset.tertiary
            )
        }
        // 2️⃣ Dynamic colour (Material You)
        themeState.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        // 3️⃣ Static fallback
        darkTheme -> darkColorScheme(
            primary = Purple80, secondary = PurpleGrey80, tertiary = Pink80
        )
        else -> lightColorScheme(
            primary = Purple40, secondary = PurpleGrey40, tertiary = Pink40
        )
    }

    // Synchronise the status-bar colour with the theme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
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
