package com.example.flashcards.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NeonBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0x332563EB),
    onPrimaryContainer = Color(0xFF93C5FD),
    secondary = NeonCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0x3306B6D4),
    onSecondaryContainer = Color(0xFFA5F3FC),
    background = Slate950,
    surface = Slate900,
    onBackground = Slate100,
    onSurface = Slate100,
    error = NeonRose,
    onError = Color.White,
    outline = Slate700,
    surfaceVariant = GlassPanelBg,
    onSurfaceVariant = Slate400
)

@Composable
fun FlashCardsTheme(
    darkTheme: Boolean = true, // Force modern dark glassmorphism theme
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = AppTypography,
        content = content
    )
}
