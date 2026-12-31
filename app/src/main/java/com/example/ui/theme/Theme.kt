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
    primary = JadEmerald,
    onPrimary = Color.White,
    primaryContainer = JadEmeraldContainer,
    onPrimaryContainer = JadEmeraldDark,
    secondary = WeamRose,
    onSecondary = Color.White,
    secondaryContainer = WeamRoseContainer,
    onSecondaryContainer = Color(0xFF5D112C),
    tertiary = JadGold,
    onTertiary = Color(0xFF281D00),
    tertiaryContainer = JadGoldContainer,
    onTertiaryContainer = Color(0xFF423100),
    background = CreamBackground,
    onBackground = InkOnLight,
    surface = CreamSurface,
    onSurface = InkOnLight,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = InkMutedOnLight,
    outline = OutlineLight,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF410002),
)

private val DarkColorScheme = darkColorScheme(
    primary = JadEmeraldLight,
    onPrimary = Color(0xFF00391E),
    primaryContainer = JadEmeraldContainerDark,
    onPrimaryContainer = Color(0xFFA7F7CD),
    secondary = WeamRoseLight,
    onSecondary = Color(0xFF5D112C),
    secondaryContainer = WeamRoseContainerDark,
    onSecondaryContainer = Color(0xFFFFD9E2),
    tertiary = JadGold,
    onTertiary = Color(0xFF281D00),
    tertiaryContainer = JadGoldContainerDark,
    onTertiaryContainer = Color(0xFFFFE590),
    background = ForestBackground,
    onBackground = InkOnDark,
    surface = ForestSurface,
    onSurface = InkOnDark,
    surfaceVariant = ForestSurfaceVariant,
    onSurfaceVariant = InkMutedOnDark,
    outline = OutlineDark,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

val JadShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun JadTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = JadTypography,
        shapes = JadShapes,
        content = content,
    )
}
