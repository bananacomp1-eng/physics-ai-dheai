package com.hash3.physicsai.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val PhysicsLightColorScheme = lightColorScheme(
    primary = VibrantEmerald,
    onPrimary = PureWhite,
    primaryContainer = EmeraldLight,
    onPrimaryContainer = DarkCharcoal,
    secondary = VibrantEmerald,
    onSecondary = PureWhite,
    background = PureWhite,
    onBackground = DarkCharcoal,
    surface = PureWhite,
    onSurface = DarkCharcoal,
    surfaceVariant = SoftLightGray,
    onSurfaceVariant = GrayText,
    outline = BorderGray
)

@Composable
fun PhysicsAITheme(
    content: @Composable () -> Unit
) {
    val colorScheme = PhysicsLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = PureWhite.toArgb()
            window.navigationBarColor = PureWhite.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = true
            insetsController.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
