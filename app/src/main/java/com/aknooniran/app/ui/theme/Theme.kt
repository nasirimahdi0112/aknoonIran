package com.aknooniran.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = BrandGreen,
    secondary = BrandYellow,
    tertiary = BrandRed,
    background = BrandDarkNavy,
    surface = BrandDarkNavy,
    onPrimary = BrandWhite,
    onSecondary = BrandDarkNavy,
    onTertiary = BrandWhite,
    onBackground = BrandWhite,
    onSurface = BrandWhite,
)

private val LightColorScheme = lightColorScheme(
    primary = BrandGreen,
    secondary = BrandYellow,
    tertiary = BrandRed,
    background = BrandWhite,
    surface = BrandWhite,
    onPrimary = BrandWhite,
    onSecondary = BrandWhite,
    onTertiary = BrandWhite,
    onBackground = BrandDarkNavy,
    onSurface = BrandDarkNavy,
)

@Composable
fun AknoonIranTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
