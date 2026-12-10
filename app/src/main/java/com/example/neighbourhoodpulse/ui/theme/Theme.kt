package com.example.neighbourhoodpulse.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = White,
    primaryContainer = Sage,
    onPrimaryContainer = ForestGreen,
    primaryFixed = Sage,
    primaryFixedDim = Mint,
    onPrimaryFixed = ForestGreen,
    onPrimaryFixedVariant = ForestGreen,
    inversePrimary = Mint,
    secondary = MutedInk,
    onSecondary = White,
    secondaryContainer = Sage,
    onSecondaryContainer = Ink,
    secondaryFixed = Sage,
    secondaryFixedDim = SoftOutline,
    onSecondaryFixed = Ink,
    onSecondaryFixedVariant = Ink,
    tertiary = AmberForeground,
    onTertiary = White,
    tertiaryContainer = AmberTint,
    onTertiaryContainer = AmberInk,
    tertiaryFixed = AmberTint,
    tertiaryFixedDim = Amber,
    onTertiaryFixed = AmberInk,
    onTertiaryFixedVariant = AmberInk,
    background = Ivory,
    onBackground = Ink,
    surface = Ivory,
    onSurface = Ink,
    surfaceVariant = Sage,
    onSurfaceVariant = MutedInk,
    surfaceContainerLowest = White,
    surfaceContainerLow = Ivory,
    surfaceContainer = LightContainer,
    surfaceContainerHigh = LightContainerHigh,
    surfaceContainerHighest = Sage,
    surfaceBright = Ivory,
    surfaceDim = LightSurfaceDim,
    inverseSurface = DarkContainer,
    inverseOnSurface = Sage,
    outline = Outline,
    outlineVariant = SoftOutline,
)

private val DarkColorScheme = darkColorScheme(
    primary = Mint,
    onPrimary = ForestGreen,
    primaryContainer = ForestGreen,
    onPrimaryContainer = Sage,
    primaryFixed = Sage,
    primaryFixedDim = Mint,
    onPrimaryFixed = ForestGreen,
    onPrimaryFixedVariant = ForestGreen,
    inversePrimary = ForestGreen,
    secondary = SoftOutline,
    onSecondary = DarkBackground,
    secondaryContainer = DarkSage,
    onSecondaryContainer = Sage,
    secondaryFixed = Sage,
    secondaryFixedDim = SoftOutline,
    onSecondaryFixed = Ink,
    onSecondaryFixedVariant = Ink,
    tertiary = DarkAmber,
    onTertiary = AmberInk,
    tertiaryContainer = DarkAmberContainer,
    onTertiaryContainer = AmberTint,
    tertiaryFixed = AmberTint,
    tertiaryFixedDim = Amber,
    onTertiaryFixed = AmberInk,
    onTertiaryFixedVariant = AmberInk,
    background = DarkBackground,
    onBackground = Sage,
    surface = DarkBackground,
    onSurface = Sage,
    surfaceVariant = DarkSage,
    onSurfaceVariant = SoftOutline,
    surfaceContainerLowest = DarkContainerLowest,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkContainer,
    surfaceContainerHigh = DarkContainerHigh,
    surfaceContainerHighest = DarkSage,
    surfaceBright = DarkContainerHigh,
    surfaceDim = DarkBackground,
    inverseSurface = Sage,
    inverseOnSurface = Ink,
    outline = DarkOutline,
    outlineVariant = DarkSage,
)

private val NeighbourhoodPulseShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NeighbourhoodPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = NeighbourhoodPulseTypography,
        shapes = NeighbourhoodPulseShapes,
        content = content,
    )
}
