package com.example.auramusic.ui.components

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.auramusic.theme.CrimsonSecondary
import com.example.auramusic.theme.TatakaeBlack
import com.example.auramusic.theme.TatakaeCard
import com.example.auramusic.theme.TatakaeSurface

/**
 * A highly tactile, Braun-inspired neumorphic industrial control button.
 * Supports square (rounded corners) and circular forms.
 * Animates scale and bezel shadows dynamically when pressed.
 * Features a glowing crimson LED indicator dot and active color overrides.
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
    activeGlowColor: Color = CrimsonSecondary
) {
    var isPressed by remember { mutableStateOf(false) }
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        label = "button_scale"
    )

    val shape = if (isCircular) CircleShape else RoundedCornerShape(12.dp)
    
    // Industrial Bezel Gradients based on pressed state
    val buttonBrush = if (isPressed) {
        Brush.verticalGradient(
            colors = listOf(TatakaeBlack, TatakaeSurface)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(TatakaeCard, TatakaeBlack)
        )
    }

    val borderColors = if (isPressed) {
        listOf(Color.Black.copy(alpha = 0.8f), Color.White.copy(alpha = 0.05f))
    } else {
        listOf(Color.White.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.6f))
    }

    Box(
        modifier = modifier
            .size(size)
            .scale(animatedScale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        try {
                            awaitRelease()
                        } finally {
                            isPressed = false
                        }
                        onClick()
                    }
                )
            }
            .clip(shape)
            .background(buttonBrush)
            .border(1.dp, Brush.verticalGradient(borderColors), shape),
        contentAlignment = Alignment.Center
    ) {
        // Glowing Background for active round play/pause buttons
        if (isCircular && isActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, activeGlowColor.copy(alpha = 0.7f), shape)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            // Draw a subtle LED status indicator dot at the top of non-play/pause active buttons
            if (!isCircular) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) activeGlowColor else Color.White.copy(alpha = 0.05f)
                        )
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Central Icon
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (isActive) activeGlowColor else Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
