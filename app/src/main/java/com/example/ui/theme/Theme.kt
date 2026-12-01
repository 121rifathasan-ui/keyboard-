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

private val DarkColorScheme = darkColorScheme(
    primary = LightTealAccent,
    onPrimary = DeepBotanical,
    primaryContainer = BotanicalSlate,
    onPrimaryContainer = SoftBotanicalContainer,
    secondary = WarmAmberAccent,
    onSecondary = OnTerracottaSoft,
    secondaryContainer = Color(0xFF4A2817),
    onSecondaryContainer = TerracottaSoft,
    tertiary = BotanicalMint,
    background = DarkInkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkInkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkInkSurfaceElevated,
    onSurfaceVariant = DarkTextMuted,
    outline = Color(0xFF324344),
    outlineVariant = Color(0xFF233031),
)

private val LightColorScheme = lightColorScheme(
    primary = DeepBotanical,
    onPrimary = Color.White,
    primaryContainer = SoftBotanicalContainer,
    onPrimaryContainer = OnSoftBotanical,
    secondary = DhakaTerracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaSoft,
    onSecondaryContainer = OnTerracottaSoft,
    tertiary = BotanicalMint,
    background = PaperIvory,
    onBackground = InkCharcoal,
    surface = Color.White,
    onSurface = InkCharcoal,
    surfaceVariant = WarmSand,
    onSurfaceVariant = MutedInk,
    outline = WarmSandBorder,
    outlineVariant = Color(0xFFEBE4D8),
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun LipiKeyboardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}
