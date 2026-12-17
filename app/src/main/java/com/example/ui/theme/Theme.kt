package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val SyskaDarkColorScheme = darkColorScheme(
    primary = CyanPulse,
    onPrimary = ObsidianVoid,
    primaryContainer = CyanMuted,
    onPrimaryContainer = TextPrimary,
    secondary = CoralKinetic,
    onSecondary = TextPrimary,
    tertiary = EmeraldFlow,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = WatchCaseDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerHigh = SurfaceElevated,
    outline = BorderSubtle,
    error = RoseHeart,
    onError = TextPrimary
)

private val SyskaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SyskaMomentTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SyskaDarkColorScheme,
        typography = SyskaTypography,
        shapes = SyskaShapes,
        content = content
    )
}
