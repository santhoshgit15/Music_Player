package com.example.auramusic.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.auramusic.theme.*

/**
 * WAVE hardware-inspired control button.
 * Light cream surface, near-black icon, soft scale micro-animation on press.
 * Active state shows the crimson accent dot indicator — like a physical LED.
 */
@Composable
fun HardwareControlButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    isCircular: Boolean = false,
    size: Dp = 48.dp,
    iconSize: Dp = 20.dp,
    activeGlowColor: Color = WaveAccent       // "glow" kept as param name for compat
) {
    var isPressed by remember { mutableStateOf(false) }

    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "button_scale"
    )

    val shape = if (isCircular) CircleShape else RoundedCornerShape(10.dp)

    // Background: circle play button gets WaveAccent fill when active, others stay cream
    val bgColor = when {
        isCircular && isActive -> WaveAccent
        isCircular             -> WaveSecondSurface
        else                   -> WaveSecondSurface
    }

    val iconTint = when {
        isCircular && isActive -> Color.White
        isActive               -> WaveAccent
        else                   -> WaveTextPrimary
    }

    Box(
        modifier = modifier
            .size(size)
            .scale(animatedScale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        try { awaitRelease() } finally { isPressed = false }
                        onClick()
                    }
                )
            }
            .clip(shape)
            .background(bgColor)
            .border(1.dp, WaveBorder, shape),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            // Tiny LED status dot above the icon for non-circular active states
            if (!isCircular) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) WaveAccent else WaveBorder
                        )
                )
                Spacer(modifier = Modifier.height(5.dp))
            }

            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
