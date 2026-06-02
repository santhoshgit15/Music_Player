package com.example.auramusic.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ─── TATAKAE Material 3 Theme ───────────────────────────────────

private val TatakaeDarkColorScheme = darkColorScheme(
    primary = CrimsonSecondary,
    onPrimary = TextWhite,
    primaryContainer = CrimsonPrimary,
    onPrimaryContainer = TextWhite,
    secondary = CrimsonPrimary,
    onSecondary = TextWhite,
    secondaryContainer = TatakaeCard,
    onSecondaryContainer = TextWhite,
    tertiary = TextGray,
    onTertiary = TextWhite,
    background = TatakaeBlack,
    onBackground = TextWhite,
    surface = TatakaeSurface,
    onSurface = TextWhite,
    surfaceVariant = TatakaeCard,
    onSurfaceVariant = TextGray,
    outline = BorderSubtle,
    outlineVariant = BorderActive,
    error = ErrorRed,
    onError = TextWhite
)

private val TatakaeLightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = CrimsonSecondary,
    onPrimaryContainer = Color.White,
    secondary = CrimsonSecondary,
    onSecondary = Color.White,
    background = LightBg,
    onBackground = Color(0xFF1A1A1A),
    surface = LightSurface,
    onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = Color(0xFF555555),
    outline = Color(0xFFDDDDDD)
)

@Composable
fun AuraMusicTheme(
    darkTheme: Boolean = true, // TATAKAE is always dark by default
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TatakaeDarkColorScheme else TatakaeLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = TatakaeBlack.toArgb()
            window.navigationBarColor = TatakaeBlack.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TatakaeTypography,
        content = content
    )
}
