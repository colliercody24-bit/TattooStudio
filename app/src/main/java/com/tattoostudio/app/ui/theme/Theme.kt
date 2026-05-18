package com.tattoostudio.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = InkBlack,
    primaryContainer = AmberDark,
    onPrimaryContainer = AmberLight,
    secondary = AmberLight,
    onSecondary = InkCharcoal,
    secondaryContainer = Color(0xFF3D2E00),
    onSecondaryContainer = AmberGlow,
    tertiary = CrimsonRed,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF3D0000),
    background = InkBlack,
    onBackground = TextPrimary,
    surface = InkCharcoal,
    onSurface = TextPrimary,
    surfaceVariant = InkCard,
    onSurfaceVariant = TextSecondary,
    outline = InkBorder,
    outlineVariant = Color(0xFF3A3A4A),
    error = Color(0xFFFF6B6B),
    onError = InkBlack
)

@Composable
fun TattooStudioTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = InkBlack.toArgb()
            window.navigationBarColor = InkBlack.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
