package com.yu212.habitcalendar.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = MonoPrimary,
    secondary = MonoSecondary,
    tertiary = MonoTertiary,
    surface = androidx.compose.ui.graphics.Color(0xFF121212),
    background = androidx.compose.ui.graphics.Color(0xFF0F0F0F),
    onPrimary = androidx.compose.ui.graphics.Color(0xFFE6E6E6),
    onSecondary = androidx.compose.ui.graphics.Color(0xFFE0E0E0),
    onSurface = androidx.compose.ui.graphics.Color(0xFFE6E6E6),
    onBackground = androidx.compose.ui.graphics.Color(0xFFE6E6E6)
)

private val LightColorScheme = lightColorScheme(
    primary = MonoPrimary,
    secondary = MonoSecondary,
    tertiary = MonoTertiary,
    surface = MonoSurface,
    background = MonoBackground,
    onPrimary = MonoOnPrimary,
    onSecondary = MonoOnSurface,
    onSurface = MonoOnSurface,
    onBackground = MonoOnSurface

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun HabitCalendarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
