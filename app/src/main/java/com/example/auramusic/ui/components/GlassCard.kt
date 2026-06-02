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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.auramusic.theme.*

// Dynamic glow modifier for dark industrial cards
fun Modifier.glow(
    color: Color,
    borderRadius: Dp = 24.dp,
    blurRadius: Dp = 12.dp,
    offsetY: Dp = 2.dp,
    offsetX: Dp = 0.dp
) = this.drawBehind {
    drawIntoCanvas { canvas ->
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()
        frameworkPaint.color = color.toArgb()
        frameworkPaint.setShadowLayer(
            blurRadius.toPx(),
            offsetX.toPx(),
            offsetY.toPx(),
            color.toArgb()
        )
        canvas.drawRoundRect(
            left = 0f,
            top = 0f,
            right = size.width,
            bottom = size.height,
            radiusX = borderRadius.toPx(),
            radiusY = borderRadius.toPx(),
            paint = paint
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderRadius: Dp = 24.dp,
    glowColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    // TATAKAE is a solid dark luxury interface. We use TatakaeCard or TatakaeSurface.
    val bgColor = TatakaeCard
    val borderColor = BorderSubtle

    val shape = RoundedCornerShape(borderRadius)

    // Crimson/Red glow for highlighted items, otherwise subtle shadow or no glow
    val glowModifier = if (glowColor != null) {
        modifier.glow(color = glowColor.copy(alpha = 0.15f), borderRadius = borderRadius)
    } else {
        modifier
    }

    Box(
        modifier = glowModifier
            .clip(shape)
            .background(bgColor)
            .border(
                BorderStroke(1.dp, borderColor),
                shape
            )
    ) {
        content()
    }
}

// Convenient alias for DarkCard
@Composable
fun DarkCard(
    modifier: Modifier = Modifier,
    borderRadius: Dp = 16.dp,
    glowColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    GlassCard(
        modifier = modifier,
        borderRadius = borderRadius,
        glowColor = glowColor,
        content = content
    )
}
