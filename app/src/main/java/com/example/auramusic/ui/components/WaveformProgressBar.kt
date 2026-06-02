package com.example.auramusic.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auramusic.theme.CrimsonPrimary
import com.example.auramusic.theme.CrimsonSecondary
import com.example.auramusic.theme.TatakaeSurface
import com.example.auramusic.theme.TextGray
import java.util.Random

/**
 * A premium hardware-style interactive audio waveform timeline.
 * Generates a unique, deterministic waveform pattern for each song.
 * Tapping or dragging across the waveform adjusts the song playback position.
 */
@Composable
fun WaveformProgressBar(
    progress: Long,
    duration: Long,
    songId: String?,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val progressPercent = if (duration > 0) progress.toFloat() / duration.toFloat() else 0f
    
    // Waveform rendering configuration
    val barsCount = 60
    val seed = songId?.hashCode()?.toLong() ?: 9999L
    val heights = remember(seed) {
        val rand = Random(seed)
        FloatArray(barsCount) {
            // Generate heights with a smooth bell-like distribution on both ends
            val normalizedIndex = it.toFloat() / (barsCount - 1)
            val bellFactor = 1f - Math.pow((normalizedIndex - 0.5f) * 2.0, 2.0).toFloat().coerceIn(0f, 1f)
            0.15f + (0.7f * rand.nextFloat() + 0.15f * bellFactor)
        }
    }

    var canvasWidth by remember { mutableStateOf(0f) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Waveform Visual Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .pointerInput(seed, duration) {
                    detectTapGestures { offset ->
                        if (canvasWidth > 0 && duration > 0) {
                            val fraction = (offset.x / canvasWidth).coerceIn(0f, 1f)
                            onSeek((fraction * duration).toLong())
                        }
                    }
                }
                .pointerInput(seed, duration) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        if (canvasWidth > 0 && duration > 0) {
                            val fraction = (change.position.x / canvasWidth).coerceIn(0f, 1f)
                            onSeek((fraction * duration).toLong())
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                canvasWidth = size.width
                val width = size.width
                val height = size.height
                val centerY = height / 2

                val activeColor = CrimsonSecondary // Glowing crimson red
                val inactiveColor = TatakaeSurface // Dark tactile surface
                val playheadColor = CrimsonSecondary // Matching crimson for pointer

                val gapRatio = 0.4f // 40% gap between bars
                val totalSlots = barsCount + (barsCount - 1) * gapRatio
                val barWidth = width / totalSlots
                val gapWidth = barWidth * gapRatio

                // Draw each waveform bar
                for (i in 0 until barsCount) {
                    val barHeight = heights[i] * height * 0.75f
                    val x = i * (barWidth + gapWidth) + (barWidth / 2)
                    
                    // Determine if this bar has been traversed by the playhead
                    val barPercent = i.toFloat() / (barsCount - 1)
                    val isPastPlayhead = progressPercent >= barPercent
                    val barColor = if (isPastPlayhead) activeColor else inactiveColor

                    drawLine(
                        color = barColor,
                        start = Offset(x, centerY - barHeight / 2),
                        end = Offset(x, centerY + barHeight / 2),
                        strokeWidth = barWidth,
                        cap = StrokeCap.Round
                    )
                }

                // Draw glowing Playhead Line
                val playheadX = progressPercent * width
                
                // Draw dynamic bottom pointer/glow
                drawCircle(
                    color = playheadColor.copy(alpha = 0.25f),
                    radius = 8f,
                    center = Offset(playheadX, centerY)
                )
                
                drawLine(
                    color = playheadColor,
                    start = Offset(playheadX, 0f),
                    end = Offset(playheadX, height),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Time Indicator Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val currMin = progress / 1000 / 60
            val currSec = (progress / 1000) % 60
            val durMin = duration / 1000 / 60
            val durSec = (duration / 1000) % 60

            Text(
                text = String.format("%d:%02d", currMin, currSec),
                fontSize = 11.sp,
                color = TextGray
            )
            Text(
                text = String.format("%d:%02d", durMin, durSec),
                fontSize = 11.sp,
                color = TextGray
            )
        }
    }
}
