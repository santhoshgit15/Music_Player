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
import com.example.auramusic.theme.*
import java.util.Random

/**
 * WAVE minimal waveform timeline.
 * Warm grey inactive bars, deep crimson played bars, fine 2dp crimson playhead.
 * Tap or drag to seek.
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

    val barsCount = 60
    val seed = songId?.hashCode()?.toLong() ?: 9999L
    val heights = remember(seed) {
        val rand = Random(seed)
        FloatArray(barsCount) {
            val norm = it.toFloat() / (barsCount - 1)
            val bell = 1f - Math.pow((norm - 0.5f) * 2.0, 2.0).toFloat().coerceIn(0f, 1f)
            0.15f + (0.65f * rand.nextFloat() + 0.20f * bell)
        }
    }

    var canvasWidth by remember { mutableStateOf(0f) }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .pointerInput(seed, duration) {
                    detectTapGestures { offset ->
                        if (canvasWidth > 0 && duration > 0) {
                            onSeek(((offset.x / canvasWidth).coerceIn(0f, 1f) * duration).toLong())
                        }
                    }
                }
                .pointerInput(seed, duration) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        if (canvasWidth > 0 && duration > 0) {
                            onSeek(((change.position.x / canvasWidth).coerceIn(0f, 1f) * duration).toLong())
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                canvasWidth = size.width
                val width = size.width
                val height = size.height
                val centerY = height / 2

                // WAVE color palette
                val activeColor   = WaveAccent              // Deep crimson
                val inactiveColor = Color(0xFFDDDAD6)       // Warm light grey

                val gapRatio = 0.35f
                val totalSlots = barsCount + (barsCount - 1) * gapRatio
                val barWidth = width / totalSlots
                val gapWidth = barWidth * gapRatio

                for (i in 0 until barsCount) {
                    val barHeight = heights[i] * height * 0.72f
                    val x = i * (barWidth + gapWidth) + (barWidth / 2)
                    val barPercent = i.toFloat() / (barsCount - 1)
                    val isPast = progressPercent >= barPercent

                    drawLine(
                        color = if (isPast) activeColor else inactiveColor,
                        start = Offset(x, centerY - barHeight / 2),
                        end   = Offset(x, centerY + barHeight / 2),
                        strokeWidth = barWidth,
                        cap = StrokeCap.Round
                    )
                }

                // Fine 2dp playhead line — no glow, no circle
                val playheadX = progressPercent * width
                drawLine(
                    color = WaveAccent,
                    start = Offset(playheadX, 0f),
                    end   = Offset(playheadX, height),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val currMin = progress / 1000 / 60
            val currSec = (progress / 1000) % 60
            val durMin  = duration / 1000 / 60
            val durSec  = (duration / 1000) % 60

            Text(
                text = String.format("%d:%02d", currMin, currSec),
                fontSize = 11.sp,
                color = WaveTextSecondary
            )
            Text(
                text = String.format("%d:%02d", durMin, durSec),
                fontSize = 11.sp,
                color = WaveTextSecondary
            )
        }
    }
}
