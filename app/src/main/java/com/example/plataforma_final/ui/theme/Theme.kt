package com.example.plataforma_final.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = NeutralWhite,
    primaryContainer = AccentLavender,
    onPrimaryContainer = PrimaryPurpleDark,
    secondary = PrimaryPurpleDark,
    onSecondary = NeutralWhite,
    background = NeutralWhite,
    onBackground = PrimaryPurpleDark,
    surface = NeutralWhite,
    onSurface = PrimaryPurpleDark,
    surfaceVariant = AccentLavender,
    onSurfaceVariant = NeutralGray,
    outline = PrimaryPurple.copy(alpha = 0.4f)
)

@Composable
fun TutoresTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}