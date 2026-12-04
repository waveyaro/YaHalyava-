package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = CoralContainerLight,
    onPrimaryContainer = OnCoralContainerLight,
    secondary = EmeraldSecondary,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = OnEmeraldContainerLight,
    tertiary = AmberGold,
    onTertiary = Color(0xFF1F1600),
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = OnAmberContainerLight,
    background = WarmBackgroundLight,
    onBackground = InkPrimaryLight,
    surface = CardSurfaceLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = OutlineLight,
    error = ErrorRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = CoralPrimaryDark,
    onPrimary = Color(0xFF3E1002),
    primaryContainer = CoralContainerDark,
    onPrimaryContainer = Color(0xFFFFDBD1),
    secondary = EmeraldSecondaryDark,
    onSecondary = Color(0xFF002923),
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = Color(0xFFA7F3E9),
    tertiary = AmberGoldDark,
    onTertiary = Color(0xFF2B1E00),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = Color(0xFFFFE49E),
    background = DarkBackground,
    onBackground = InkPrimaryDark,
    surface = DarkSurface,
    onSurface = InkPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = InkSecondaryDark,
    outline = DarkOutline,
    error = ErrorRedDark,
    onError = Color(0xFF3B0909)
)

val YaHalyavaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun YaHalyavaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = YaHalyavaTypography,
        shapes = YaHalyavaShapes,
        content = content
    )
}
