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

private val KeyoraDarkColorScheme = darkColorScheme(
    primary = SkyCyanAccent,
    onPrimary = KeyoraMidnight,
    primaryContainer = KeyoraIndigo,
    onPrimaryContainer = KeyoraSoftIndigo,
    secondary = GoldAmberAccent,
    onSecondary = KeyoraOnAmberSoft,
    secondaryContainer = Color(0xFF3A2809),
    onSecondaryContainer = KeyoraAmberSoft,
    tertiary = KeyoraCyanGlow,
    background = ObsidianBackground,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = ObsidianTextMuted,
    outline = Color(0xFF2B3B5E),
    outlineVariant = Color(0xFF1B2742),
)

private val KeyoraLightColorScheme = lightColorScheme(
    primary = KeyoraIndigo,
    onPrimary = Color.White,
    primaryContainer = KeyoraSoftIndigo,
    onPrimaryContainer = KeyoraOnSoftIndigo,
    secondary = KeyoraCyan,
    onSecondary = Color.White,
    secondaryContainer = KeyoraCyanSoft,
    onSecondaryContainer = KeyoraOnCyanSoft,
    tertiary = KeyoraAmber,
    background = IcePorcelain,
    onBackground = MidnightInk,
    surface = Color.White,
    onSurface = MidnightInk,
    surfaceVariant = CoolSlateSurface,
    onSurfaceVariant = SlateMuted,
    outline = CoolSlateBorder,
    outlineVariant = Color(0xFFDBE5F3),
)

val KeyoraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
)

@Composable
fun KeyoraKeyboardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) KeyoraDarkColorScheme else KeyoraLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = KeyoraShapes,
        content = content,
    )
}
