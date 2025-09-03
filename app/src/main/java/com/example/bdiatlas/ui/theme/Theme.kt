package com.example.bdiatlas.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = BurundiGreen,
    onPrimary = BurundiWhite,
    secondary = BurundiRed,
    onSecondary = BurundiWhite,
    background = LightBackground,
    surface = BurundiWhite
)

private val DarkScheme = darkColorScheme(
    primary = BurundiGreen,
    onPrimary = BurundiWhite,
    secondary = BurundiRed,
    onSecondary = BurundiWhite,
    background = DarkBg,
    surface = DarkSurface
)

@Composable
fun BdiAtlasTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkScheme else LightScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colors.background.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
