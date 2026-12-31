package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AcademicSlateColorScheme = lightColorScheme(
    primary = AcademicNavy,
    onPrimary = Color.White,
    primaryContainer = AcademicNavyTint,
    onPrimaryContainer = AcademicNavy,
    secondary = AcademicTeal,
    onSecondary = Color.White,
    secondaryContainer = AcademicTealTint,
    onSecondaryContainer = AcademicTealInk,
    tertiary = PracticalIndigo,
    onTertiary = Color.White,
    tertiaryContainer = PracticalIndigoTint,
    onTertiaryContainer = PracticalIndigo,
    background = SlateCanvas,
    onBackground = InkPrimary,
    surface = CardSurface,
    onSurface = InkPrimary,
    surfaceVariant = CardSurfaceTinted,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CardSurface,
    surfaceContainerLow = SlateCanvas,
    surfaceContainer = CardSurfaceTinted,
    surfaceContainerHigh = SlateCanvasBand,
    surfaceContainerHighest = SlateCanvasBand,
    outline = SlateBorderStrong,
    outlineVariant = SlateBorder,
    error = UrgentCrimson,
    onError = Color.White,
    errorContainer = UrgentCrimsonTint,
    onErrorContainer = UrgentCrimson
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun AHCPhysicsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AcademicSlateColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
