package com.example.auramusic.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.example.auramusic.theme.CrimsonSecondary
import com.example.auramusic.theme.TextGray

/**
 * A hardware-inspired unified audio control deck.
 * Aligns the tactile rotary volume dial on the left and the industrial neumorphic buttons on the right.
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
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // --- Left Section: Rotary Volume Column ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.wrapContentWidth()
        ) {
            RotaryVolumeDial(
                volume = volume,
                onVolumeChanged = onVolumeChanged,
                modifier = Modifier.size(80.dp)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "— VOLUME +",
                fontSize = 8.sp,
                color = TextGray.copy(alpha = 0.5f),
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // --- Right Section: Neumorphic Playback Controls Row ---
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Shuffle Button
            HardwareControlButton(
                onClick = onShuffleToggle,
                icon = Icons.Default.Shuffle,
                contentDescription = "Shuffle",
                isActive = shuffle,
                size = 42.dp,
                iconSize = 16.dp,
                activeGlowColor = CrimsonSecondary
            )

            // 2. Previous Button
            HardwareControlButton(
                onClick = onPrevious,
                icon = Icons.Default.SkipPrevious,
                contentDescription = "Previous",
                size = 42.dp,
                iconSize = 20.dp,
                activeGlowColor = CrimsonSecondary
            )

            // 3. Main Play/Pause Button (Large Circular Bezel)
            HardwareControlButton(
                onClick = onPlayPause,
                icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Play/Pause",
                isActive = isPlaying,
                isCircular = true,
                size = 62.dp,
                iconSize = 28.dp,
                activeGlowColor = CrimsonSecondary
            )

            // 4. Next Button
            HardwareControlButton(
                onClick = onNext,
                icon = Icons.Default.SkipNext,
                contentDescription = "Next",
                size = 42.dp,
                iconSize = 20.dp,
                activeGlowColor = CrimsonSecondary
            )

            // 5. Repeat Button
            val repeatIcon = when (repeat) {
                Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne
                else -> Icons.Default.Repeat
            }
            HardwareControlButton(
                onClick = onRepeatToggle,
                icon = repeatIcon,
                contentDescription = "Repeat",
                isActive = (repeat != Player.REPEAT_MODE_OFF),
                size = 42.dp,
                iconSize = 16.dp,
                activeGlowColor = CrimsonSecondary
            )
        }
    }
}
