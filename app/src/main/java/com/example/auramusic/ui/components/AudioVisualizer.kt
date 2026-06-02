package com.example.auramusic.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.auramusic.theme.CrimsonPrimary
import com.example.auramusic.theme.CrimsonSecondary
import com.example.auramusic.theme.CrimsonDim
import kotlin.math.sin

@Composable
fun AudioVisualizer(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false
) {
    // Continuous infinite time transition for smooth wave locomotion
    val infiniteTransition = rememberInfiniteTransition(label = "visualizer_time")
    
    // Wave speed: faster when playing, slow breathing when paused
    val speed = if (isPlaying) 6f else 1.5f
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (100000 / speed).toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time_offset"
    )

    // Wave amplitude: high when playing, low breathing when paused
    val amplitudeTransition = rememberInfiniteTransition(label = "amplitude_pulse")
    val pulseScale by amplitudeTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "amplitude_pulse_val"
    )

    val baseAmplitude = if (isPlaying) 40f else 10f
    val waveCount = 3

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val centerY = height / 2

        // Draw multiple intersecting sine waves
        for (i in 0 until waveCount) {
            val path = Path()
            path.moveTo(0f, centerY)

            val frequency = 0.01f + (i * 0.003f)
            val amplitude = (baseAmplitude + (i * 8f)) * pulseScale
            val phaseShift = i * 2.0f
            
            for (x in 0..width.toInt() step 5) {
                // Wave formula: y = sin(x * freq + time + phase) * amp
                val y = centerY + sin(x * frequency + time + phaseShift) * amplitude
                path.lineTo(x.toFloat(), y.toFloat())
            }

            val color = when (i) {
                0 -> CrimsonPrimary
                1 -> CrimsonSecondary
                else -> CrimsonDim
            }

            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.05f),
                        color.copy(alpha = 0.7f),
                        color.copy(alpha = 0.05f)
                    )
                ),
                style = Stroke(width = 4f + (i * 1.5f))
            )
        }
    }
}
