package com.example.auramusic.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.auramusic.theme.*

// ─── WAVE Surface Cards ─────────────────────────────────────────
// Clean white/cream cards with a subtle 1dp warm-grey border.
// No blur, no glow, no shadow magic. Just physical surfaces.

fun Modifier.glow(
    color: Color,
    borderRadius: Dp = 24.dp,
    blurRadius: Dp = 12.dp,
    offsetY: Dp = 2.dp,
    offsetX: Dp = 0.dp
) = this  // No glow in WAVE

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderRadius: Dp = 16.dp,
    glowColor: Color? = null,        // ignored — kept for API compatibility
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(borderRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(WaveSurface)
            .border(BorderStroke(1.dp, WaveBorder), shape)
    ) {
        content()
    }
}

// MinimalCard — cream secondary surface, used for album/playlist thumbnails, list rows
@Composable
fun MinimalCard(
    modifier: Modifier = Modifier,
    borderRadius: Dp = 12.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(borderRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(WaveSecondSurface)
            .border(BorderStroke(1.dp, WaveBorder), shape)
    ) {
        content()
    }
}

// DarkCard — alias to MinimalCard (keeps existing screen imports compiling)
@Composable
fun DarkCard(
    modifier: Modifier = Modifier,
    borderRadius: Dp = 12.dp,
    glowColor: Color? = null,        // ignored
    content: @Composable BoxScope.() -> Unit
) = MinimalCard(modifier = modifier, borderRadius = borderRadius, content = content)
