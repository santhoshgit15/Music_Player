package com.example.auramusic.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.example.auramusic.theme.*

/**
 * WAVE Unified Playback Control Deck.
 *
 * Row 1 — Playback buttons: ♥  ⏮  ▶/⏸  ⏭  ⇄
 * Row 2 — Three hardware rotary knobs: VOLUME · PROGRESS · BASS
 *
 * The PROGRESS knob maps to the song seek position.
 * The BASS knob is a cosmetic preference retained in ViewModel state.
 */
@Composable
fun PlaybackControlDeck(
    volume: Float,
    onVolumeChanged: (Float) -> Unit,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    shuffle: Boolean,
    onShuffleToggle: () -> Unit,
    repeat: Int,
    onRepeatToggle: () -> Unit,
    // Progress knob
    progress: Float = 0f,
    onProgressChanged: (Float) -> Unit = {},
    // Bass knob (cosmetic state)
    bass: Float = 0.5f,
    onBassChanged: (Float) -> Unit = {},
    // Favorite
    isFavorite: Boolean = false,
    onFavoriteToggle: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // ── Row 1: Playback Controls ──────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Favorite
            HardwareControlButton(
                onClick = onFavoriteToggle,
                icon = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorite",
                isActive = isFavorite,
                size = 44.dp,
                iconSize = 18.dp
            )

            // Previous
            HardwareControlButton(
                onClick = onPrevious,
                icon = Icons.Default.SkipPrevious,
                contentDescription = "Previous",
                size = 44.dp,
                iconSize = 22.dp
            )

            // Play / Pause (large, circle)
            HardwareControlButton(
                onClick = onPlayPause,
                icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Play/Pause",
                isActive = isPlaying,
                isCircular = true,
                size = 64.dp,
                iconSize = 30.dp
            )

            // Next
            HardwareControlButton(
                onClick = onNext,
                icon = Icons.Default.SkipNext,
                contentDescription = "Next",
                size = 44.dp,
                iconSize = 22.dp
            )

            // Shuffle
            HardwareControlButton(
                onClick = onShuffleToggle,
                icon = Icons.Default.Shuffle,
                contentDescription = "Shuffle",
                isActive = shuffle,
                size = 44.dp,
                iconSize = 18.dp
            )
        }

        // ── Row 2: Three Rotary Knobs ────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            // VOLUME
            KnobWithLabel(
                value = volume,
                onValueChanged = onVolumeChanged,
                label = "VOLUME"
            )

            // PROGRESS
            KnobWithLabel(
                value = progress,
                onValueChanged = onProgressChanged,
                label = "PROGRESS"
            )

            // BASS
            KnobWithLabel(
                value = bass,
                onValueChanged = onBassChanged,
                label = "BASS"
            )
        }
    }
}

@Composable
private fun KnobWithLabel(
    value: Float,
    onValueChanged: (Float) -> Unit,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        RotaryKnob(
            value = value,
            onValueChanged = onValueChanged,
            modifier = Modifier.size(86.dp)
        )
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = WaveTextDisabled,
            letterSpacing = 2.sp,
            textAlign = TextAlign.Center
        )
    }
}
