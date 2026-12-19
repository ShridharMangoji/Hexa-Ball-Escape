package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HexaDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = SpaceVoid,
    primaryContainer = MazeNavy,
    onPrimaryContainer = TextWhite,
    secondary = NeonPurple,
    onSecondary = TextWhite,
    secondaryContainer = NeonPurpleDark,
    onSecondaryContainer = TextWhite,
    tertiary = RewardGold,
    onTertiary = SpaceVoid,
    background = SpaceVoid,
    onBackground = TextWhite,
    surface = SpaceCard,
    onSurface = TextWhite,
    surfaceVariant = SpaceCardElevated,
    onSurfaceVariant = TextMuted,
    error = DangerRed,
    onError = TextWhite,
    outline = OutlineGlow
)

val HexaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HexaBallTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HexaDarkColorScheme,
        typography = HexaTypography,
        shapes = HexaShapes,
        content = content
    )
}
