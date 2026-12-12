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

private val TypelyDarkColorScheme = darkColorScheme(
    primary = SkyCyanAccent,
    onPrimary = TypelyMidnight,
    primaryContainer = TypelyIndigo,
    onPrimaryContainer = TypelySoftIndigo,
    secondary = GoldAmberAccent,
    onSecondary = TypelyOnAmberSoft,
    secondaryContainer = Color(0xFF3A2809),
    onSecondaryContainer = TypelyAmberSoft,
    tertiary = TypelyCyanGlow,
    background = ObsidianBackground,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurface,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = ObsidianTextMuted,
    outline = Color(0xFF2B3B5E),
    outlineVariant = Color(0xFF1B2742),
)

private val TypelyLightColorScheme = lightColorScheme(
    primary = TypelyIndigo,
    onPrimary = Color.White,
    primaryContainer = TypelySoftIndigo,
    onPrimaryContainer = TypelyOnSoftIndigo,
    secondary = TypelyCyan,
    onSecondary = Color.White,
    secondaryContainer = TypelyCyanSoft,
    onSecondaryContainer = TypelyOnCyanSoft,
    tertiary = TypelyAmber,
    background = IcePorcelain,
    onBackground = MidnightInk,
    surface = Color.White,
    onSurface = MidnightInk,
    surfaceVariant = CoolSlateSurface,
    onSurfaceVariant = SlateMuted,
    outline = CoolSlateBorder,
    outlineVariant = Color(0xFFDBE5F3),
)

val TypelyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
)

@Composable
fun TypelyKeyboardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) TypelyDarkColorScheme else TypelyLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = TypelyShapes,
        content = content,
    )
}
