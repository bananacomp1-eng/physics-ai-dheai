package com.hash3.physicsai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PhysicsLightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = PureWhite,
    primaryContainer = PrimaryGreenLight,
    onPrimaryContainer = DarkCharcoal,
    secondary = MediumGray,
    onSecondary = PureWhite,
    background = PureWhite,
    onBackground = DarkCharcoal,
    surface = PureWhite,
    onSurface = DarkCharcoal,
    surfaceVariant = SoftLightGray,
    onSurfaceVariant = MediumGray,
    outline = BorderGray
)

@Composable
fun PhysicsAITheme(
    content: @Composable () -> Unit
) {
    val colorScheme = PhysicsLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
