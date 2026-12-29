package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DataGuardLightColorScheme = lightColorScheme(
    primary = GuardBlue,
    onPrimary = PureWhite,
    primaryContainer = GuardBlueSoft,
    onPrimaryContainer = GuardBlueInk,
    secondary = SafeEmerald,
    onSecondary = PureWhite,
    secondaryContainer = SafeEmeraldSoft,
    onSecondaryContainer = SafeEmerald,
    tertiary = WarningAmber,
    onTertiary = PureWhite,
    tertiaryContainer = WarningAmberSoft,
    onTertiaryContainer = WarningAmber,
    error = CriticalCrimson,
    onError = PureWhite,
    errorContainer = CriticalCrimsonSoft,
    onErrorContainer = CriticalCrimsonDark,
    background = PureWhite,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SoftSurface,
    surfaceContainer = SurfaceMuted,
    surfaceContainerHigh = SurfaceMuted,
    surfaceContainerHighest = HairlineBorder,
    outline = HairlineStrong,
    outlineVariant = HairlineBorder,
)

val DataGuardShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun DataGuardTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DataGuardLightColorScheme,
        typography = DataGuardTypography,
        shapes = DataGuardShapes,
        content = content,
    )
}
