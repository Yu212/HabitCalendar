package com.yu212.habitcalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = darkColorScheme(
    primary = MonoPrimary,
    secondary = MonoSecondary,
    tertiary = MonoTertiary,
    surface = MonoSurface,
    background = MonoBackground,
    onPrimary = MonoOnPrimary,
    onSecondary = MonoOnSurface,
    onSurface = MonoOnSurface,
    onBackground = MonoOnSurface
)

@Composable
fun HabitCalendarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}
