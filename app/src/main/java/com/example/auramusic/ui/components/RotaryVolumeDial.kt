package com.example.auramusic.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.auramusic.theme.*
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * A realistic rotary volume dial based on high-end hardware audio equipment.
 * Renders circular tick marks (LEDs) around it which light up in crimson red based on the volume.
 * Users can rotate the knob clockwise and counter-clockwise to adjust the music volume.
 */
@Composable
fun RotaryVolumeDial(
    volume: Float,
    onVolumeChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    // 270 degrees sweep with a 90 degrees gap at the bottom.
    // Face-down is 90 degrees in Standard polar coordinates (0 is right, 90 is down, 180 is left, 270 is up).
    // Sweep starts at 135 degrees (bottom-left) and ends at 405 (which is 45) degrees (bottom-right).
    val startAngle = 135f
    val sweepAngle = 270f
    val endAngle = startAngle + sweepAngle

    var canvasSize by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(100.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val centerX = canvasSize.x / 2
                    val centerY = canvasSize.y / 2
                    val touchX = change.position.x
                    val touchY = change.position.y

                    val dx = touchX - centerX
                    val dy = touchY - centerY

                    // Calculate touch angle in radians, convert to degrees (0 to 360)
                    var angleDeg = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()
                    if (angleDeg < 0) {
                        angleDeg += 360f
                    }

                    // Map touch angle to relative angle from startAngle (135 deg)
                    var relativeAngle = angleDeg - startAngle
                    if (relativeAngle < 0) {
                        relativeAngle += 360f
                    }

                    // Check if the relative angle falls in the 270-degree active range or the 90-degree dead zone.
                    val newVolume = when {
                        relativeAngle <= sweepAngle -> {
                            // Inside active sweep
                            relativeAngle / sweepAngle
                        }
                        relativeAngle > sweepAngle && relativeAngle <= 315f -> {
                            // Dead zone closer to startAngle (0 volume)
                            0f
                        }
                        else -> {
                            // Dead zone closer to endAngle (1.0 volume)
                            1f
                        }
                    }
                    onVolumeChanged(newVolume.coerceIn(0f, 1f))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            canvasSize = Offset(size.width, size.height)
            val centerX = size.width / 2
            val centerY = size.height / 2
            val radius = size.width.coerceAtMost(size.height) / 2

            // Colors mapping to TATAKAE dark luxury palette
            val shadowColor = Color.Black.copy(alpha = 0.6f)
            val crimsonRed = CrimsonSecondary
            val dimLed = Color(0xFF221113) // Muted deep dark red

            // --- 1. Draw Outer Shadow & Bezel Area ---
            drawCircle(
                color = shadowColor,
                radius = radius * 0.82f,
                center = Offset(centerX, centerY + 4f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(TatakaeCard, TatakaeBlack),
                    center = Offset(centerX, centerY),
                    radius = radius * 0.85f
                ),
                radius = radius * 0.8f,
                center = Offset(centerX, centerY)
            )

            // --- 2. Draw Crimson LED Ticks Around Dial ---
            val numTicks = 18
            val tickRadius = radius * 0.9f
            for (i in 0 until numTicks) {
                val tickAngleDeg = startAngle + i * (sweepAngle / (numTicks - 1))
                val tickAngleRad = Math.toRadians(tickAngleDeg.toDouble())
                val tickX = centerX + tickRadius * cos(tickAngleRad).toFloat()
                val tickY = centerY + tickRadius * sin(tickAngleRad).toFloat()

                // Decide if LED is active
                val tickVolumeThresh = i.toFloat() / (numTicks - 1)
                val isActive = volume >= tickVolumeThresh

                if (isActive) {
                    // Glowing active red LED
                    drawCircle(
                        color = crimsonRed.copy(alpha = 0.3f),
                        radius = 7f,
                        center = Offset(tickX, tickY)
                    )
                    drawCircle(
                        color = crimsonRed,
                        radius = 4f,
                        center = Offset(tickX, tickY)
                    )
                } else {
                    // Inactive dim grey/red LED
                    drawCircle(
                        color = dimLed,
                        radius = 4f,
                        center = Offset(tickX, tickY)
                    )
                }
            }

            // --- 3. Draw Neumorphic Knob Body ---
            val knobRadius = radius * 0.65f
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(TatakaeCard, TatakaeBlack)
                ),
                radius = knobRadius,
                center = Offset(centerX, centerY)
            )
            
            // Subtle inner concentric ring for industrial texture
            drawCircle(
                color = Color.White.copy(alpha = 0.03f),
                radius = knobRadius * 0.8f,
                center = Offset(centerX, centerY),
                style = Stroke(width = 2f)
            )

            // --- 4. Draw Radial Value Indicator Line ---
            val currentAngle = startAngle + volume * sweepAngle
            val currentAngleRad = Math.toRadians(currentAngle.toDouble())
            
            // Indicator starts from 20% out from center to 85% of knob radius
            val lineStartRadius = knobRadius * 0.2f
            val lineEndRadius = knobRadius * 0.85f

            val startX = centerX + lineStartRadius * cos(currentAngleRad).toFloat()
            val startY = centerY + lineStartRadius * sin(currentAngleRad).toFloat()
            val endX = centerX + lineEndRadius * cos(currentAngleRad).toFloat()
            val endY = centerY + lineEndRadius * sin(currentAngleRad).toFloat()

            drawLine(
                color = crimsonRed,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            
            // Small subtle center metal cap
            drawCircle(
                color = TatakaeSurface,
                radius = knobRadius * 0.15f,
                center = Offset(centerX, centerY)
            )
        }
    }
}
