package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RunForLifeColorScheme = darkColorScheme(
    primary = SandyPlatform,
    onPrimary = SilhouetteBlack,
    primaryContainer = PauseBoxBg,
    onPrimaryContainer = SandyPlatform,
    secondary = CoralTitle,
    onSecondary = CreamText,
    secondaryContainer = TerracottaCloudDark,
    onSecondaryContainer = CreamText,
    tertiary = DoorActiveYellow,
    onTertiary = SilhouetteBlack,
    background = CrimsonSky,
    onBackground = CreamText,
    surface = CrimsonDeep,
    onSurface = CreamText,
    surfaceVariant = AmberOchreDeep,
    onSurfaceVariant = SandyPlatform,
    outline = SandyPlatformDark,
    error = SpikeDangerRed,
    onError = CreamText
)

private val RunForLifeShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp)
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
