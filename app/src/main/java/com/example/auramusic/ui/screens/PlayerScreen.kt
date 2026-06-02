package com.example.auramusic.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.auramusic.data.playback.PlaybackState
import com.example.auramusic.ui.components.AudioVisualizer
import com.example.auramusic.ui.components.GlassCard
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FullPlayerScreen(
    viewModel: MusicViewModel,
    onMinimize: () -> Unit,
    onLyricsToggle: () -> Unit
) {
    val song by viewModel.currentSong.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val progress by viewModel.currentPosition.collectAsStateWithLifecycle()
    val duration by viewModel.duration.collectAsStateWithLifecycle()
    val shuffle by viewModel.shuffleMode.collectAsStateWithLifecycle()
    val repeat by viewModel.repeatMode.collectAsStateWithLifecycle()
    val volume by viewModel.volume.collectAsStateWithLifecycle()

    // Dynamic cover colors (dynamic background)
    val colors by viewModel.artworkColors.collectAsStateWithLifecycle()

    val progressPercent = if (duration > 0) progress.toFloat() / duration.toFloat() else 0f

    // Standard infinite rotation animation for the Album Art Cover (rotates only when playing)
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl_rotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )

    // Breathing cover art scale animation depending on playback
    val scaleTransition = rememberInfiniteTransition(label = "cover_scale")
    val breathingScale by scaleTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // Like button pop animation state
    val scope = rememberCoroutineScope()
    var likeScale = remember { Animatable(1f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors[0].copy(alpha = 0.35f),
                        colors[1].copy(alpha = 0.2f),
                        DarkBg
                    )
                )
            )
    ) {
        // 1. Interactive Header (Close button & Sleep Timer details)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(28.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onMinimize) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Minimize",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = "AURA RESONANCE",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.6f),
                    letterSpacing = 4.sp
                )

                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // 2. Main Centered Album Art Cover (rotating anime-style glass frame)
            song?.let { activeSong ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        modifier = Modifier
                            .size(300.dp)
                            .scale(if (isPlaying) breathingScale else 0.96f),
                        borderRadius = 150.dp, // Circle frame like a gorgeous vinyl disk
                        glowColor = colors[0].copy(alpha = 0.5f)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                                .clip(CircleShape)
                        ) {
                            AsyncImage(
                                model = activeSong.artworkUri,
                                contentDescription = "Artwork",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .rotate(if (isPlaying) rotationAngle else 0f)
                            )

                            // Inner vinyl record overlay circle
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(DarkBg.copy(alpha = 0.9f))
                                    .border(2.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                                    .align(Alignment.Center)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f))
                                        .align(Alignment.Center)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 3. Track Title, Artist Name & Glowing Like Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeSong.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeSong.artist,
                            fontSize = 15.sp,
                            color = Color.White.copy(alpha = 0.6f),
                            maxLines = 1
                        )
                    }

                    IconButton(
                        onClick = {
                            viewModel.toggleFavorite(activeSong)
                            scope.launch {
                                likeScale.animateTo(1.5f, animationSpec = spring(dampingRatio = 0.4f))
                                likeScale.animateTo(1f)
                            }
                        },
                        modifier = Modifier.scale(likeScale.value)
                    ) {
                        Icon(
                            imageVector = if (activeSong.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (activeSong.isFavorite) AuraPink else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Custom Pulsing Waveform Visualizer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                ) {
                    AudioVisualizer(isPlaying = isPlaying)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 5. Seekable Progress Bar Slider with neon custom thumb
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = progressPercent,
                        onValueChange = {
                            viewModel.seekTo((it * duration).toLong())
                        },
                        colors = SliderDefaults.colors(
                            activeTrackColor = AuraBlue,
                            inactiveTrackColor = Color.White.copy(alpha = 0.1f),
                            thumbColor = AuraPink
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val currMin = progress / 1000 / 60
                        val currSec = (progress / 1000) % 60
                        val durMin = duration / 1000 / 60
                        val durSec = (duration / 1000) % 60

                        Text(
                            text = String.format("%02d:%02d", currMin, currSec),
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                        Text(
                            text = String.format("%02d:%02d", durMin, durSec),
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 6. Cybernetic Floating Glass controllers card
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    borderRadius = 24.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Shuffle toggle
                        IconButton(onClick = { viewModel.toggleShuffle() }) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (shuffle) AuraBlue else Color.White.copy(alpha = 0.4f),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // Skip Prev
                        IconButton(onClick = { viewModel.previous() }) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Prev",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        // Play/Pause Floating Circle Button
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.sweepGradient(
                                        colors = listOf(AuraPurple, AuraPink, AuraBlue, AuraPurple)
                                    )
                                )
                                .clickable { viewModel.playPause() },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(DarkBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        // Skip Next
                        IconButton(onClick = { viewModel.next() }) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        // Repeat toggle
                        IconButton(onClick = { viewModel.toggleRepeat() }) {
                            val repIcon = when (repeat) {
                                Player.REPEAT_MODE_ALL -> Icons.Default.Repeat
                                Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne
                                else -> Icons.Default.Repeat
                            }
                            Icon(
                                imageVector = repIcon,
                                contentDescription = "Repeat",
                                tint = if (repeat != Player.REPEAT_MODE_OFF) AuraPink else Color.White.copy(alpha = 0.4f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 7. Lyrics & Queue shortcuts bottom drawer buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onLyricsToggle() }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "Lyrics",
                            tint = AuraBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Synced Lyrics",
                            color = AuraBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Volume controller slider
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.width(130.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeDown,
                            contentDescription = "Volume",
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                        Slider(
                            value = volume,
                            onValueChange = { viewModel.setVolume(it) },
                            colors = SliderDefaults.colors(
                                activeTrackColor = AuraPink,
                                inactiveTrackColor = Color.White.copy(alpha = 0.1f),
                                thumbColor = AuraPink
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } ?: run {
                // Song is null
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Select a frequency to synthesize", color = Color.White.copy(alpha = 0.4f))
                }
            }
        }
    }
}
