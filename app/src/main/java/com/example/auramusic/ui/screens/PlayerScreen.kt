package com.example.auramusic.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.auramusic.ui.components.*
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.theme.*
import kotlinx.coroutines.launch

/**
 * A redesigned FullPlayerScreen presenting a premium, minimalist, hardware-inspired interface.
 * Mimics high-end Braun audio equipment, classic turntables, and vintage synthesizers.
 */
@Composable
fun FullPlayerScreen(
    viewModel: MusicViewModel,
    onMinimize: () -> Unit,
    onLyricsToggle: () -> Unit
) {
    val song by viewModel.currentSong.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val progress by viewModel.currentPosition.collectAsStateWithLifecycle()
    val duration by viewModel.duration.collectAsStateWithLifecycle()
    val shuffle by viewModel.shuffleMode.collectAsStateWithLifecycle()
    val repeat by viewModel.repeatMode.collectAsStateWithLifecycle()
    val volume by viewModel.volume.collectAsStateWithLifecycle()

    // Dynamic dynamic artwork colors for soft background glow
    val colors by viewModel.artworkColors.collectAsStateWithLifecycle()
    val dominantColor = colors.getOrElse(0) { CrimsonSecondary }
    val secondaryColor = colors.getOrElse(1) { TatakaeBlack }

    // Vinyl infinite rotation angle
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl_rotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )

    // Animated Mechanical Tone-Arm Rotation Angle.
    // Pivots smoothly onto the vinyl when music is playing (26 degrees), returns to rest position (0 degrees) when paused.
    val toneArmAngle by animateFloatAsState(
        targetValue = if (isPlaying) 26f else 0f,
        animationSpec = spring(
            dampingRatio = 0.58f,
            stiffness = Spring.StiffnessLow
        ),
        label = "tonearm_angle"
    )

    // Favorite heart button press pop animation
    val scope = rememberCoroutineScope()
    val favoriteScale = remember { Animatable(1f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        dominantColor.copy(alpha = 0.12f),
                        secondaryColor.copy(alpha = 0.05f),
                        TatakaeBlack
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // --- 1. Top Section: Header Deck ---
            Column {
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
                            tint = TextWhite,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "TATAKAE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CrimsonSecondary, // Premium Crimson Red
                            letterSpacing = 5.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.size(16.dp)) {
                            AudioVisualizer(isPlaying = isPlaying)
                        }
                    }

                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = TextWhite.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            song?.let { activeSong ->
                // --- 2. Turntable Deck Section ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.1f),
                    contentAlignment = Alignment.Center
                ) {
                    // Solid dark premium turntable chassis card
                    DarkCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp),
                        borderRadius = 20.dp,
                        glowColor = dominantColor.copy(alpha = 0.12f)
                    ) {
                        // Turntable inner layout
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Subtle Braun label
                            Text(
                                text = "L10 NOW PLAYING DIRECT DRIVE DECK",
                                fontSize = 8.sp,
                                color = TextGray.copy(alpha = 0.4f),
                                letterSpacing = 2.sp,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(16.dp)
                            )

                            // A. Rotating Vinyl Album Cover (Offset Left)
                            Box(
                                modifier = Modifier
                                    .size(230.dp)
                                    .align(Alignment.CenterStart)
                                    .padding(start = 16.dp)
                                    .clip(CircleShape)
                                    .background(TatakaeBlack)
                                    .border(1.dp, BorderSubtle, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                // Real vinyl grooves background
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val vinylRadius = size.width / 2
                                    // Draw subtle metallic/vinyl concentric grooves
                                    for (r in 1..8) {
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.02f),
                                            radius = vinylRadius * (0.3f + r * 0.08f),
                                            style = Stroke(width = 1f)
                                        )
                                    }
                                }

                                // Central Album Artwork
                                Box(
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clip(CircleShape)
                                        .rotate(if (isPlaying) rotationAngle else 0f)
                                ) {
                                    AsyncImage(
                                        model = activeSong.artworkUri,
                                        contentDescription = "Artwork",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                // Center Spindle Cap (Metal center piece)
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(TatakaeSurface)
                                        .border(2.dp, BorderActive, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Spindle pin
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(CrimsonSecondary, CrimsonPrimary)
                                                )
                                            )
                                    )
                                }
                            }

                            // B. Animated Mechanical Tone-Arm Box (Pivot Top Right)
                            Box(
                                modifier = Modifier
                                    .width(80.dp)
                                    .height(240.dp)
                                    .align(Alignment.TopEnd)
                                    .padding(end = 12.dp)
                                    .graphicsLayer {
                                        transformOrigin = TransformOrigin(0.5f, 0.08f)
                                        rotationZ = toneArmAngle
                                    }
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cx = size.width / 2
                                    val cy = size.height * 0.08f // Top-center pivot center

                                    // 1. Pivot metallic base rings
                                    drawCircle(
                                        color = TatakaeBlack,
                                        radius = 32f,
                                        center = Offset(cx, cy)
                                    )
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(TatakaeCard, TatakaeSurface)
                                        ),
                                        radius = 20f,
                                        center = Offset(cx, cy)
                                    )
                                    drawCircle(
                                        color = BorderActive,
                                        radius = 8f,
                                        center = Offset(cx, cy)
                                    )

                                    // 2. Counterweight cylinder (extends above pivot)
                                    val cwTop = cy - 30f
                                    val cwBottom = cy - 8f
                                    drawLine(
                                        color = TatakaeBlack,
                                        start = Offset(cx, cwTop),
                                        end = Offset(cx, cwBottom),
                                        strokeWidth = 24f,
                                        cap = StrokeCap.Round
                                    )

                                    // 3. Slender Silver Tone-Arm Shaft
                                    drawLine(
                                        brush = Brush.linearGradient(
                                            colors = listOf(Color(0xFFC0BFC6), Color(0xFF76757D))
                                        ),
                                        start = Offset(cx, cy),
                                        end = Offset(cx, size.height - 42f),
                                        strokeWidth = 5f,
                                        cap = StrokeCap.Round
                                    )

                                    // 4. Headshell/cartridge (angled towards left to face vinyl track)
                                    val headTopX = cx
                                    val headTopY = size.height - 42f
                                    val headBottomX = cx - 12f
                                    val headBottomY = size.height - 10f

                                    drawLine(
                                        color = TatakaeBlack,
                                        start = Offset(headTopX, headTopY),
                                        end = Offset(headBottomX, headBottomY),
                                        strokeWidth = 14f,
                                        cap = StrokeCap.Square
                                    )

                                    // Glowing crimson LED needle tracking light on the headshell
                                    drawCircle(
                                        color = CrimsonSecondary,
                                        radius = 3f,
                                        center = Offset(headBottomX + 2f, headBottomY - 4f)
                                    )
                                }
                            }
                        }
                    }
                }

                // --- 3. Track Info Details Section ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeSong.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = activeSong.artist,
                            fontSize = 14.sp,
                            color = CrimsonSecondary, // Crimson Red artist label
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    IconButton(
                        onClick = {
                            viewModel.toggleFavorite(activeSong)
                            scope.launch {
                                favoriteScale.animateTo(1.4f, animationSpec = spring(dampingRatio = 0.4f))
                                favoriteScale.animateTo(1f)
                            }
                        },
                        modifier = Modifier.scale(favoriteScale.value)
                    ) {
                        Icon(
                            imageVector = if (activeSong.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (activeSong.isFavorite) CrimsonSecondary else TextGray,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // --- 4. Premium Unified Control Deck Card ---
                DarkCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    borderRadius = 22.dp,
                    glowColor = Color.Black.copy(alpha = 0.4f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Waveform Timeline Seekable Progress Section
                        WaveformProgressBar(
                            progress = progress,
                            duration = duration,
                            songId = activeSong.id,
                            onSeek = { position ->
                                viewModel.seekTo(position)
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Braun Premium Hardware Control Deck
                        PlaybackControlDeck(
                            volume = volume,
                            onVolumeChanged = { newVolume ->
                                viewModel.setVolume(newVolume)
                            },
                            isPlaying = isPlaying,
                            onPlayPause = {
                                viewModel.playPause()
                            },
                            onNext = {
                                viewModel.next()
                            },
                            onPrevious = {
                                viewModel.previous()
                            },
                            shuffle = shuffle,
                            onShuffleToggle = {
                                viewModel.toggleShuffle()
                            },
                            repeat = repeat,
                            onRepeatToggle = {
                                viewModel.toggleRepeat()
                            }
                        )
                    }
                }

                // --- 5. Bottom Section: Lyrics Toggle & Compact Padding ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 20.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onLyricsToggle() }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "Synced Lyrics",
                            tint = CrimsonSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Synced Lyrics",
                            color = TextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } ?: run {
                // Handle null state
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Select a track to start playback",
                        color = TextGray,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
