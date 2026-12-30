package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalGameTheme = staticCompositionLocalOf { GameThemes.classicCream }

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NumberFusionTheme(
    gameTheme: GameThemeSpec = GameThemes.classicCream,
    content: @Composable () -> Unit
) {
    val colorScheme = if (gameTheme.isDark) {
        darkColorScheme(
            primary = gameTheme.accentPrimary,
            onPrimary = Color.White,
            secondary = gameTheme.accentSecondary,
            onSecondary = Color.White,
            tertiary = gameTheme.accentGold,
            onTertiary = InkDark,
            background = gameTheme.background,
            onBackground = gameTheme.textPrimary,
            surface = gameTheme.cardSurface,
            onSurface = gameTheme.textPrimary,
            surfaceVariant = gameTheme.boardOuter,
            onSurfaceVariant = gameTheme.textSecondary,
            outline = gameTheme.boardBorder
        )
    } else {
        lightColorScheme(
            primary = gameTheme.accentPrimary,
            onPrimary = Color.White,
            secondary = gameTheme.accentSecondary,
            onSecondary = InkDark,
            tertiary = gameTheme.accentGold,
            onTertiary = InkDark,
            background = gameTheme.background,
            onBackground = gameTheme.textPrimary,
            surface = gameTheme.cardSurface,
            onSurface = gameTheme.textPrimary,
            surfaceVariant = gameTheme.boardOuter,
            onSurfaceVariant = gameTheme.textSecondary,
            outline = gameTheme.boardBorder
        )
    }

    CompositionLocalProvider(LocalGameTheme provides gameTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
