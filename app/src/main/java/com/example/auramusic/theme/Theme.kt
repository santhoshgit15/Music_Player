package com.example.auramusic.theme

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ─── WAVE Material 3 Theme ──────────────────────────────────────
// Premium minimalist light theme. Hardware-inspired. No dark mode.

private val WaveLightColorScheme = lightColorScheme(
    primary            = WaveAccent,
    onPrimary          = Color.White,
    primaryContainer   = WaveSecondSurface,
    onPrimaryContainer = WaveTextPrimary,
    secondary          = WaveTextSecondary,
    onSecondary        = Color.White,
    secondaryContainer = WaveCard,
    onSecondaryContainer = WaveTextPrimary,
    tertiary           = WaveTextDisabled,
    onTertiary         = Color.White,
    background         = WaveBackground,
    onBackground       = WaveTextPrimary,
    surface            = WaveSurface,
    onSurface          = WaveTextPrimary,
    surfaceVariant     = WaveSecondSurface,
    onSurfaceVariant   = WaveTextSecondary,
    outline            = WaveBorder,
    outlineVariant     = WaveDivider,
    error              = Color(0xFFB00020),
    onError            = Color.White
)

@Composable
fun AuraMusicTheme(
    darkTheme: Boolean = false, // WAVE is always light
    content: @Composable () -> Unit
) {
    val colorScheme = WaveLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = WaveBackground.toArgb()
            window.navigationBarColor = WaveSurface.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = true   // dark icons on light status bar
                isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WaveTypography,
        content = content
    )
}
