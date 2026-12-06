package com.novelreader.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PaperScheme = lightColorScheme(
    background = PaperBackground,
    surface = PaperSurface,
    surfaceContainerHigh = PaperSurfaceHigh,
    onBackground = PaperInk,
    onSurface = PaperInk,
    onSurfaceVariant = PaperInkMuted,
    primary = PaperAccent,
    onPrimary = PaperBackground,
    outlineVariant = PaperDivider,
)

private val NightScheme = darkColorScheme(
    background = NightBackground,
    surface = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    onBackground = NightInk,
    onSurface = NightInk,
    onSurfaceVariant = NightInkMuted,
    primary = NightAccent,
    onPrimary = NightBackground,
    outlineVariant = NightDivider,
)

/**
 * App-wide theme. Follows the system dark setting by default;
 * the reader screen can override it with its own night toggle.
 */
@Composable
fun NovelReaderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) NightScheme else PaperScheme,
        typography = AppTypography,
        content = content,
    )
}
