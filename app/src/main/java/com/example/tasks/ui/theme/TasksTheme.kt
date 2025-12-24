package com.example.tasks.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import android.os.Build

// Новогодние цвета
val ChristmasRed = Color(0xFFD32F2F)
val ChristmasGreen = Color(0xFF388E3C)
val ChristmasGold = Color(0xFFFFD700)
val SnowWhite = Color(0xFFFFFFFF)
val HolidayBlue = Color(0xFF1976D2)

val NewYearDarkColorScheme = darkColorScheme(
    primary = ChristmasGreen,
    secondary = ChristmasRed,
    tertiary = ChristmasGold,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = SnowWhite,
    onSecondary = SnowWhite,
    onBackground = SnowWhite,
    onSurface = SnowWhite.copy(alpha = 0.87f)
)

val NewYearLightColorScheme = lightColorScheme(
    primary = ChristmasGreen,
    secondary = ChristmasRed,
    tertiary = ChristmasGold,
    background = Color(0xFFFFFBF5),
    surface = Color(0xFFFFFFFF),
    onPrimary = SnowWhite,
    onSecondary = SnowWhite,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F)
)

@Composable
fun Lab9Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> NewYearDarkColorScheme
        else -> NewYearLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}