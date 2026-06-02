package com.example.auramusic.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.auramusic.theme.*

// Dynamic glow modifier for glassmorphic cards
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
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) GlassBgDark else GlassBgLight
    val borderColor = if (isDark) GlassBorderDark else GlassBorderLight

    val shape = RoundedCornerShape(borderRadius)

    // Base glowing modifier if color is present
    val glowModifier = if (glowColor != null) {
        modifier.glow(color = glowColor.copy(alpha = 0.15f), borderRadius = borderRadius)
    } else {
        modifier
    }

    Box(
        modifier = glowModifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        bgColor,
                        bgColor.copy(alpha = 0.4f)
                    )
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        colors = listOf(
                            borderColor,
                            borderColor.copy(alpha = 0.1f)
                        )
                    )
                ),
                shape
            )
    ) {
        content()
    }
}
