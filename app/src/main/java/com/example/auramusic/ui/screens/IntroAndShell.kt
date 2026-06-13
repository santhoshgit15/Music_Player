package com.example.auramusic.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.ui.draw.alpha
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import com.example.auramusic.*
import com.example.auramusic.data.repository.Song
import com.example.auramusic.ui.viewmodel.HomeViewModel
import com.example.auramusic.ui.viewmodel.LibraryViewModel
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.ui.viewmodel.SearchViewModel
import com.example.auramusic.theme.*
import kotlinx.coroutines.*

// ─────────────────────────────────────────────────────────────────
// SPLASH SCREEN
// Simple, calm. WAVE wordmark scales in on warm background. No effects.
// ─────────────────────────────────────────────────────────────────
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 400, easing = EaseOut)
            )
        }
        delay(900)
        alpha.animateTo(0f, animationSpec = tween(durationMillis = 300, easing = EaseIn))
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
        ) {
            // Minimal dot logo
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(WaveTextPrimary),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(WaveBackground)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "WAVE",
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 8.sp,
                color = WaveTextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Minimal. Focused. Beautiful.",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = WaveTextSecondary,
                letterSpacing = 1.sp
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// SHELL TABS
// ─────────────────────────────────────────────────────────────────
enum class ShellTab(val title: String, val activeIcon: ImageVector, val inactiveIcon: ImageVector) {
    HOME("Home", Icons.Default.Home, Icons.Outlined.Home),
    LIBRARY("Library", Icons.Default.LibraryMusic, Icons.Outlined.LibraryMusic),
    SEARCH("Search", Icons.Default.Search, Icons.Outlined.Search),
    FAVORITES("Favorites", Icons.Default.Favorite, Icons.Outlined.FavoriteBorder),
    SETTINGS("Settings", Icons.Default.Settings, Icons.Outlined.Settings)
}

// ─────────────────────────────────────────────────────────────────
// SHELL SCREEN
// ─────────────────────────────────────────────────────────────────
@Composable
fun ShellScreen(
    onNavigate: (NavKey) -> Unit,
    musicViewModel: MusicViewModel,
    homeViewModel: HomeViewModel,
    libraryViewModel: LibraryViewModel,
    searchViewModel: SearchViewModel
) {
    var activeTab by remember { mutableStateOf(ShellTab.HOME) }
    var isPlayerExpanded by remember { mutableStateOf(false) }

    val currentSong by musicViewModel.currentSong.collectAsStateWithLifecycle()
    val isPlaying   by musicViewModel.isPlaying.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveBackground)
    ) {
        // ── Main content column ───────────────────────────────────
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Animated crossfade between tabs
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220, easing = EaseOut)) togetherWith
                        fadeOut(animationSpec = tween(180, easing = EaseIn))
                    },
                    label = "tab_content"
                ) { tab ->
                    when (tab) {
                        ShellTab.HOME     -> HomeScreen(homeViewModel, musicViewModel, onNavigate)
                        ShellTab.LIBRARY  -> LibraryScreen(libraryViewModel, musicViewModel, onNavigate)
                        ShellTab.SEARCH   -> SearchScreen(searchViewModel, musicViewModel, onNavigate)
                        ShellTab.FAVORITES -> FavoritesScreen(homeViewModel, musicViewModel, onNavigate)
                        ShellTab.SETTINGS -> SettingsScreen(musicViewModel, homeViewModel, onNavigate)
                    }
                }
            }

            // Bottom spacing so content doesn't sit behind mini-player + nav
            Spacer(modifier = Modifier.height(if (currentSong != null) 152.dp else 72.dp))
        }

        // ── Sticky bottom overlay: mini-player + nav ──────────────
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            // Mini player (slides in when a song is active)
            AnimatedVisibility(
                visible = currentSong != null,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(320, easing = EaseOutCubic)
                ) + fadeIn(animationSpec = tween(280)),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(260, easing = EaseInCubic)
                ) + fadeOut(animationSpec = tween(220))
            ) {
                currentSong?.let { song ->
                    WaveMiniPlayer(
                        song = song,
                        isPlaying = isPlaying,
                        musicViewModel = musicViewModel,
                        onExpandClick = { isPlayerExpanded = true }
                    )
                }
            }

            // Bottom navigation bar
            WaveBottomBar(activeTab = activeTab, onTabSelected = { activeTab = it })
        }

        // ── Full-screen player overlay ────────────────────────────
        AnimatedVisibility(
            visible = isPlayerExpanded,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(420, easing = EaseOutCubic)
            ) + fadeIn(animationSpec = tween(320)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(360, easing = EaseInCubic)
            ) + fadeOut(animationSpec = tween(260))
        ) {
            FullPlayerScreen(
                viewModel = musicViewModel,
                onMinimize = { isPlayerExpanded = false },
                onLyricsToggle = {}
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// MINI PLAYER BAR
// Minimal white bar, thin crimson progress line, square album art.
// ─────────────────────────────────────────────────────────────────
@Composable
fun WaveMiniPlayer(
    song: Song,
    isPlaying: Boolean,
    musicViewModel: MusicViewModel,
    onExpandClick: () -> Unit
) {
    val progress  by musicViewModel.currentPosition.collectAsStateWithLifecycle()
    val duration  by musicViewModel.duration.collectAsStateWithLifecycle()
    val progressPercent = if (duration > 0) progress.toFloat() / duration.toFloat() else 0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(WaveSurface)
            .clickable { onExpandClick() }
    ) {
        // Top border
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(WaveBorder)
        )

        Column {
            Spacer(modifier = Modifier.height(1.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Album art
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(WaveSecondSurface)
                ) {
                    AsyncImage(
                        model = song.artworkUri,
                        contentDescription = "Cover",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        color = WaveTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = song.artist,
                        color = WaveTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }

                // Previous
                IconButton(onClick = { musicViewModel.previous() }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = WaveTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Play / Pause
                IconButton(onClick = { musicViewModel.playPause() }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = WaveTextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Next
                IconButton(onClick = { musicViewModel.next() }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = WaveTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Progress line at the very bottom of the bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(WaveDivider)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressPercent)
                        .height(2.dp)
                        .background(WaveAccent)
                )
            }
        }
    }
}

// Keep legacy name so the existing ShellScreen instantiation compiles if referenced elsewhere
@Composable
fun MiniPlayerBar(
    song: Song,
    isPlaying: Boolean,
    musicViewModel: MusicViewModel,
    onExpandClick: () -> Unit
) = WaveMiniPlayer(song, isPlaying, musicViewModel, onExpandClick)

// ─────────────────────────────────────────────────────────────────
// BOTTOM NAVIGATION BAR
// Pure white, 1dp top border, icon-only, no glow, no labels.
// ─────────────────────────────────────────────────────────────────
@Composable
fun WaveBottomBar(
    activeTab: ShellTab,
    onTabSelected: (ShellTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(WaveSurface)
    ) {
        // Top hairline divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(WaveBorder)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 1.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShellTab.entries.forEach { tab ->
                val isActive = activeTab == tab

                val iconScale by animateFloatAsState(
                    targetValue = if (isActive) 1.1f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "nav_icon_scale_${tab.name}"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onTabSelected(tab) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (isActive) tab.activeIcon else tab.inactiveIcon,
                            contentDescription = tab.title,
                            tint = if (isActive) WaveTextPrimary else WaveTextDisabled,
                            modifier = Modifier
                                .size(22.dp)
                                .scale(iconScale)
                        )
                        // Small active dot indicator under icon
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(if (isActive) WaveAccent else Color.Transparent)
                        )
                    }
                }
            }
        }
    }
}

// Legacy alias
@Composable
fun GlassmorphicBottomBar(
    activeTab: ShellTab,
    onTabSelected: (ShellTab) -> Unit
) = WaveBottomBar(activeTab = activeTab, onTabSelected = onTabSelected)
