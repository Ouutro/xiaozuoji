package com.example.drinkdiary.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DrinkDiaryColors = lightColorScheme(
    primary = Coral,
    onPrimary = WarmSurface,
    primaryContainer = SoftCoral,
    onPrimaryContainer = Ink,
    secondary = TeaBrown,
    onSecondary = WarmSurface,
    tertiary = WaterBlue,
    onTertiary = WarmSurface,
    background = WarmPaper,
    onBackground = Ink,
    surface = WarmSurface,
    onSurface = Ink,
    surfaceVariant = SoftCoral,
    onSurfaceVariant = MutedInk,
    outline = OutlineWarm
)

@Composable
fun DrinkDiaryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DrinkDiaryColors,
        typography = DrinkDiaryTypography,
        content = content
    )
}
