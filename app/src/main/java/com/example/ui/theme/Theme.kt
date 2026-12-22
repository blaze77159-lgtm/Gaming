package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorMixElevated = androidx.compose.ui.graphics.Color(0xFF20243C)

private val BlazeDarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = PureWhite,
    primaryContainer = NeonPurpleSoft,
    onPrimaryContainer = NeonPurple,
    secondary = ElectricBlue,
    onSecondary = VoidBlack,
    secondaryContainer = ElectricBlueSoft,
    onSecondaryContainer = ElectricBlue,
    tertiary = CyberEmerald,
    onTertiary = VoidBlack,
    tertiaryContainer = CyberEmeraldSoft,
    onTertiaryContainer = CyberEmerald,
    error = CrimsonPulse,
    onError = PureWhite,
    errorContainer = CrimsonPulseSoft,
    onErrorContainer = CrimsonPulse,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    surfaceContainerHighest = ColorMixElevated,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineBright,
)

val BlazeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun BlazeGamingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BlazeDarkColorScheme,
        typography = BlazeTypography,
        shapes = BlazeShapes,
        content = content,
    )
}
