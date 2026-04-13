package com.example.todoapp.ui.theme

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────────────────────
// Material 3 baseline palette — fallback on Android < 12
// ─────────────────────────────────────────────────────────────────────────────

val Purple80     = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80       = Color(0xFFEFB8C8)

val Purple40     = Color(0xFF6650A4)
val PurpleGrey40 = Color(0xFF625B71)
val Pink40       = Color(0xFF7D5260)

// ─────────────────────────────────────────────────────────────────────────────
// Curated colour presets for the in-app colour picker
// ─────────────────────────────────────────────────────────────────────────────

/** A named colour preset that users can choose from in Settings. */
data class ThemePreset(
    val name: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val primaryDark: Color,
    val secondaryDark: Color,
    val tertiaryDark: Color
)

val ThemePresets = listOf(
    ThemePreset(
        name = "Default Purple",
        primary = Purple40,        secondary = PurpleGrey40,   tertiary = Pink40,
        primaryDark = Purple80,    secondaryDark = PurpleGrey80, tertiaryDark = Pink80
    ),
    ThemePreset(
        name = "Ocean Blue",
        primary = Color(0xFF1565C0), secondary = Color(0xFF0277BD), tertiary = Color(0xFF00838F),
        primaryDark = Color(0xFF90CAF9), secondaryDark = Color(0xFF81D4FA), tertiaryDark = Color(0xFF80DEEA)
    ),
    ThemePreset(
        name = "Forest Green",
        primary = Color(0xFF2E7D32), secondary = Color(0xFF558B2F), tertiary = Color(0xFF00695C),
        primaryDark = Color(0xFFA5D6A7), secondaryDark = Color(0xFFC5E1A5), tertiaryDark = Color(0xFF80CBC4)
    ),
    ThemePreset(
        name = "Sunset Orange",
        primary = Color(0xFFE65100), secondary = Color(0xFFBF360C), tertiary = Color(0xFFF9A825),
        primaryDark = Color(0xFFFFCC80), secondaryDark = Color(0xFFFFAB91), tertiaryDark = Color(0xFFFFF59D)
    ),
    ThemePreset(
        name = "Rose Pink",
        primary = Color(0xFFC2185B), secondary = Color(0xFF880E4F), tertiary = Color(0xFF6A1B9A),
        primaryDark = Color(0xFFF48FB1), secondaryDark = Color(0xFFCE93D8), tertiaryDark = Color(0xFFB39DDB)
    ),
    ThemePreset(
        name = "Slate Grey",
        primary = Color(0xFF455A64), secondary = Color(0xFF37474F), tertiary = Color(0xFF546E7A),
        primaryDark = Color(0xFFB0BEC5), secondaryDark = Color(0xFF90A4AE), tertiaryDark = Color(0xFF78909C)
    ),
    ThemePreset(
        name = "Indigo Night",
        primary = Color(0xFF283593), secondary = Color(0xFF1A237E), tertiary = Color(0xFF4527A0),
        primaryDark = Color(0xFF9FA8DA), secondaryDark = Color(0xFF8C9EFF), tertiaryDark = Color(0xFFB39DDB)
    ),
    ThemePreset(
        name = "Teal Calm",
        primary = Color(0xFF00796B), secondary = Color(0xFF00695C), tertiary = Color(0xFF0097A7),
        primaryDark = Color(0xFF80CBC4), secondaryDark = Color(0xFF4DB6AC), tertiaryDark = Color(0xFF80DEEA)
    )
)
