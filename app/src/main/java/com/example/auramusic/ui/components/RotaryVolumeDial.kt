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
 * WAVE Premium Hardware Rotary Knob.
 *
 * Looks like a high-end physical rotary control — machined aluminium body,
 * engraved dot tick marks around the bezel, a deep crimson indicator line.
 * Drag rotates the knob and updates the value [0..1].
 *
 * @param value        Current position 0.0 to 1.0
 * @param onValueChanged  Callback with new value on drag
 */
@Composable
fun RotaryKnob(
    value: Float,
    onValueChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    // 270° sweep, 90° dead zone at the bottom (standard knob geometry)
    val startAngle = 135f
    val sweepAngle = 270f

    var canvasSize by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(86.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val cx = canvasSize.x / 2
                    val cy = canvasSize.y / 2
                    val dx = change.position.x - cx
                    val dy = change.position.y - cy

                    var angleDeg = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()
                    if (angleDeg < 0) angleDeg += 360f

                    var relative = angleDeg - startAngle
                    if (relative < 0) relative += 360f

                    val newValue = when {
                        relative <= sweepAngle -> relative / sweepAngle
                        relative > sweepAngle && relative <= 315f -> 0f
                        else -> 1f
                    }
                    onValueChanged(newValue.coerceIn(0f, 1f))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            canvasSize = Offset(size.width, size.height)
            val cx = size.width / 2
            val cy = size.height / 2
            val radius = size.width.coerceAtMost(size.height) / 2

            // ── 1. Outer bezel ring ──────────────────────────────
            drawCircle(
                color = KnobBezel,
                radius = radius * 0.98f,
                center = Offset(cx, cy)
            )

            // Subtle inner shadow for physical depth
            drawCircle(
                color = Color(0xFF000000).copy(alpha = 0.07f),
                radius = radius * 0.85f,
                center = Offset(cx, cy + 3f)
            )

            // ── 2. Tick marks (engraved dots) ────────────────────
            val numTicks = 17
            val tickRadius = radius * 0.88f
            for (i in 0 until numTicks) {
                val angle = startAngle + i * (sweepAngle / (numTicks - 1))
                val rad   = Math.toRadians(angle.toDouble())
                val tx    = cx + tickRadius * cos(rad).toFloat()
                val ty    = cy + tickRadius * sin(rad).toFloat()
                val thresh = i.toFloat() / (numTicks - 1)
                val isLit = value >= thresh

                // Lit ticks are crimson; unlit are warm grey
                drawCircle(
                    color = if (isLit) WaveAccent else KnobTickInactive,
                    radius = if (isLit) 3.5f else 2.5f,
                    center = Offset(tx, ty)
                )
            }

            // ── 3. Knob body — machined aluminium look ───────────
            val knobRadius = radius * 0.68f

            // Radial gradient: bright center → warm edge = physical convex surface
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(KnobSurface, KnobEdge),
                    center = Offset(cx - knobRadius * 0.15f, cy - knobRadius * 0.15f),
                    radius = knobRadius * 1.2f
                ),
                radius = knobRadius,
                center = Offset(cx, cy)
            )

            // Fine concentric groove (engraved ring texture)
            drawCircle(
                color = Color(0xFF000000).copy(alpha = 0.06f),
                radius = knobRadius * 0.78f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2f)
            )
            drawCircle(
                color = Color(0xFF000000).copy(alpha = 0.04f),
                radius = knobRadius * 0.58f,
                center = Offset(cx, cy),
                style = Stroke(width = 1f)
            )

            // ── 4. Indicator line (deep crimson) ─────────────────
            val indicatorAngle    = startAngle + value * sweepAngle
            val indicatorAngleRad = Math.toRadians(indicatorAngle.toDouble())
            val lineStart = knobRadius * 0.22f
            val lineEnd   = knobRadius * 0.82f

            drawLine(
                color = WaveAccent,
                start = Offset(
                    cx + lineStart * cos(indicatorAngleRad).toFloat(),
                    cy + lineStart * sin(indicatorAngleRad).toFloat()
                ),
                end = Offset(
                    cx + lineEnd * cos(indicatorAngleRad).toFloat(),
                    cy + lineEnd * sin(indicatorAngleRad).toFloat()
                ),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )

            // Tiny metal center cap
            drawCircle(
                color = KnobEdge,
                radius = knobRadius * 0.14f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.7f),
                radius = knobRadius * 0.07f,
                center = Offset(cx - knobRadius * 0.04f, cy - knobRadius * 0.04f)
            )
        }
    }
}

// ── Legacy alias — keeps PlaybackControlDeck compiling ──────────
@Composable
fun RotaryVolumeDial(
    volume: Float,
    onVolumeChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) = RotaryKnob(value = volume, onValueChanged = onVolumeChanged, modifier = modifier)
