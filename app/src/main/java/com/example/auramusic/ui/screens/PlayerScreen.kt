package com.example.auramusic.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.auramusic.ui.components.*
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.theme.*
import kotlinx.coroutines.launch

/**
 * WAVE Full Player Screen — The hero screen.
 *
 * Layout (top → bottom):
 *   Header bar (chevron · song title · menu)
 *   Large circular artwork in a premium rotary-disc frame
 *   Minimal waveform
 *   Song title + artist name
 *   Hardware control deck (buttons + 3 knobs)
 */
@Composable
fun FullPlayerScreen(
    viewModel: MusicViewModel,
    onMinimize: () -> Unit,
    onLyricsToggle: () -> Unit
) {
    val song     by viewModel.currentSong.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val progress  by viewModel.currentPosition.collectAsStateWithLifecycle()
    val duration  by viewModel.duration.collectAsStateWithLifecycle()
    val shuffle   by viewModel.shuffleMode.collectAsStateWithLifecycle()
    val repeat    by viewModel.repeatMode.collectAsStateWithLifecycle()
    val volume    by viewModel.volume.collectAsStateWithLifecycle()

    // Bass local UI state (cosmetic)
    var bass by remember { mutableStateOf(0.5f) }

    // Progress knob maps 0..1 to playback position
    val progressKnob = if (duration > 0) progress.toFloat() / duration.toFloat() else 0f

    // Disc rotation — slow, continuous, pauses when not playing
    val infiniteTransition = rememberInfiniteTransition(label = "disc_rotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "disc_angle"
    )
    // When paused, freeze the rotation at the current value
    val frozenAngle = remember { mutableStateOf(0f) }
    val displayAngle = if (isPlaying) {
        frozenAngle.value = rotationAngle
        rotationAngle
    } else {
        frozenAngle.value
    }

    // Favorite press pop animation
    val scope = rememberCoroutineScope()
    val favoriteScale = remember { Animatable(1f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // ── Top bar ───────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onMinimize) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Minimize",
                        tint = WaveTextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = song?.title ?: "—",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WaveTextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu",
                        tint = WaveTextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ── Circular album artwork — rotary disc frame ─────────
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(268.dp)
            ) {
                // Outer bezel ring
                Box(
                    modifier = Modifier
                        .size(268.dp)
                        .clip(CircleShape)
                        .background(WaveBorder)
                )

                // Inner disc shadow
                Box(
                    modifier = Modifier
                        .size(258.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE0DDD9))
                )

                // Rotating disc (artwork)
                Box(
                    modifier = Modifier
                        .size(248.dp)
                        .rotate(if (isPlaying) displayAngle else displayAngle)
                        .clip(CircleShape)
                        .background(WaveSecondSurface)
                ) {
                    AsyncImage(
                        model = song?.artworkUri,
                        contentDescription = "Album Artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Overlay concentric rings for vinyl / disc feel
                    Box(
                        modifier = Modifier
                            .size(248.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color.Black.copy(alpha = 0.08f), CircleShape)
                    )
                }

                // Center metal cap (spindle)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(WaveSurface)
                        .border(1.dp, WaveBorder, CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(WaveTextDisabled)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Waveform ──────────────────────────────────────────
            WaveformProgressBar(
                progress = progress,
                duration = duration,
                songId = song?.id,
                onSeek = { viewModel.seekTo(it) }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // ── Song info ─────────────────────────────────────────
            Text(
                text = song?.title ?: "—",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = WaveTextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = song?.artist ?: "—",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = WaveTextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── Hardware control deck ─────────────────────────────
            PlaybackControlDeck(
                volume           = volume,
                onVolumeChanged  = { viewModel.setVolume(it) },
                isPlaying        = isPlaying,
                onPlayPause      = { viewModel.playPause() },
                onNext           = { viewModel.next() },
                onPrevious       = { viewModel.previous() },
                shuffle          = shuffle,
                onShuffleToggle  = { viewModel.toggleShuffle() },
                repeat           = repeat,
                onRepeatToggle   = { viewModel.toggleRepeat() },
                progress         = progressKnob,
                onProgressChanged = { fraction ->
                    viewModel.seekTo((fraction * duration).toLong())
                },
                bass             = bass,
                onBassChanged    = { bass = it },
                isFavorite       = song?.isFavorite ?: false,
                onFavoriteToggle = {
                    song?.let {
                        scope.launch {
                            favoriteScale.animateTo(1.35f,
                                animationSpec = spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
                            favoriteScale.animateTo(1f,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium))
                        }
                        viewModel.toggleFavorite(it)
                    }
                }
            )

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}
