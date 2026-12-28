package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RunForLifeColorScheme = darkColorScheme(
    primary = AccentAmber,
    onPrimary = TwilightAbyss,
    primaryContainer = TwilightCardElevated,
    onPrimaryContainer = AccentAmber,
    secondary = AccentEmerald,
    onSecondary = TwilightAbyss,
    secondaryContainer = TwilightCard,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentCyan,
    onTertiary = TwilightAbyss,
    background = TwilightAbyss,
    onBackground = TextPrimary,
    surface = TwilightSurface,
    onSurface = TextPrimary,
    surfaceVariant = TwilightCard,
    onSurfaceVariant = TextSecondary,
    outline = TwilightBorder,
    error = AccentRose,
    onError = TextPrimary
)

private val RunForLifeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun RunForLifeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RunForLifeColorScheme,
        typography = RunForLifeTypography,
        shapes = RunForLifeShapes,
        content = content
    )
}
