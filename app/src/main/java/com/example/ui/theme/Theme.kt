package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NexonBlackBlueColorScheme = darkColorScheme(
    primary = NexonElectricBlue,
    onPrimary = Color.White,
    primaryContainer = NexonBlueContainer,
    onPrimaryContainer = NexonInkWhite,
    secondary = NexonCyanBlue,
    onSecondary = Color(0xFF001C33),
    secondaryContainer = NexonBlueContainerBright,
    onSecondaryContainer = NexonInkWhite,
    tertiary = NexonBlueGlow,
    onTertiary = Color.White,
    tertiaryContainer = NexonBlackContainerHigh,
    onTertiaryContainer = NexonCyanBlue,
    background = NexonBlackBg,
    onBackground = NexonInkWhite,
    surface = NexonBlackSurface,
    onSurface = NexonInkWhite,
    surfaceVariant = NexonBlackSurfaceVariant,
    onSurfaceVariant = NexonInkMuted,
    surfaceContainerLow = NexonBlackBg,
    surfaceContainer = NexonBlackSurface,
    surfaceContainerHigh = NexonBlackContainerHigh,
    outline = NexonOutlineBlue,
    error = NexonError,
    onError = Color(0xFF330006),
    errorContainer = NexonErrorContainer,
    onErrorContainer = NexonOnErrorContainer
)

val IaioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IaioAiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NexonBlackBlueColorScheme,
        typography = Typography,
        shapes = IaioShapes,
        content = content
    )
}
