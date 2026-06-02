package com.example.auramusic.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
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
import com.example.auramusic.ui.components.AudioVisualizer
import com.example.auramusic.ui.components.GlassCard
import com.example.auramusic.ui.viewmodel.HomeViewModel
import com.example.auramusic.ui.viewmodel.LibraryViewModel
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.ui.viewmodel.SearchViewModel
import com.example.auramusic.theme.*
import kotlinx.coroutines.*

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    val scale = remember { Animatable(0.5f) }
    val rotation = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            rotation.animateTo(
                targetValue = 360f,
                animationSpec = tween(durationMillis = 1500, easing = EaseOutCubic)
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 1000)
            )
        }
        delay(2200)
        // Transition to next screen
        alpha.animateTo(0f, animationSpec = tween(durationMillis = 500))
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF2C1654), DarkBg),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .rotate(rotation.value)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(
                            colors = listOf(AuraPurple, AuraPink, AuraBlue, AuraPurple)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(DarkBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = "Logo",
                        tint = AuraPink,
                        modifier = Modifier.size(60.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "AURA MUSIC",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp,
                color = Color.White,
                modifier = Modifier.rotate(rotation.value / 24)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Vibe in Neon Frequencies",
                fontSize = 14.sp,
                fontWeight = FontWeight.Light,
                color = AuraBlue.copy(alpha = alpha.value),
                letterSpacing = 2.sp
            )
        }
    }
}

enum class ShellTab(val title: String, val activeIcon: ImageVector, val inactiveIcon: ImageVector) {
    HOME("Home", Icons.Default.Home, Icons.Outlined.Home),
    LIBRARY("Library", Icons.Default.LibraryMusic, Icons.Outlined.LibraryMusic),
    SEARCH("Search", Icons.Default.Search, Icons.Outlined.Search),
    FAVORITES("Favorites", Icons.Default.Favorite, Icons.Outlined.FavoriteBorder),
    SETTINGS("Settings", Icons.Default.Settings, Icons.Outlined.Settings)
}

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
    var isLyricsVisible by remember { mutableStateOf(false) }

    val currentSong by musicViewModel.currentSong.collectAsStateWithLifecycle()
    val isPlaying by musicViewModel.isPlaying.collectAsStateWithLifecycle()
    val isDark = isSystemInDarkTheme()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Core Tab Contents
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeTab) {
                    ShellTab.HOME -> HomeScreen(
                        viewModel = homeViewModel,
                        musicViewModel = musicViewModel,
                        onNavigate = onNavigate
                    )
                    ShellTab.LIBRARY -> LibraryScreen(
                        viewModel = libraryViewModel,
                        musicViewModel = musicViewModel,
                        onNavigate = onNavigate
                    )
                    ShellTab.SEARCH -> SearchScreen(
                        viewModel = searchViewModel,
                        musicViewModel = musicViewModel,
                        onNavigate = onNavigate
                    )
                    ShellTab.FAVORITES -> FavoritesScreen(
                        viewModel = homeViewModel,
                        musicViewModel = musicViewModel,
                        onNavigate = onNavigate
                    )
                    ShellTab.SETTINGS -> SettingsScreen(
                        viewModel = musicViewModel,
                        homeViewModel = homeViewModel,
                        onNavigate = onNavigate
                    )
                }
            }

            // Bottom Spacing for Floating mini-player and Bottom navigation bar
            Spacer(modifier = Modifier.height(if (currentSong != null) 160.dp else 90.dp))
        }

        // Global Overlays (Sticky Bottom Mini-Player & Bottom Nav Bar)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Mini Player Bar Overlay (Visible only when media is playing/loaded)
                AnimatedVisibility(
                    visible = currentSong != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    currentSong?.let { song ->
                        MiniPlayerBar(
                            song = song,
                            isPlaying = isPlaying,
                            musicViewModel = musicViewModel,
                            onExpandClick = { isPlayerExpanded = true }
                        )
                    }
                }

                // 2. Glassmorphic Bottom Tab Navigation
                GlassmorphicBottomBar(
                    activeTab = activeTab,
                    onTabSelected = { activeTab = it }
                )
            }
        }

        // 3. Full Screen Premium Player Overlay Sheet
        AnimatedVisibility(
            visible = isPlayerExpanded,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(500, easing = EaseOutCubic)
            ) + fadeIn(),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(400, easing = EaseInCubic)
            ) + fadeOut()
        ) {
            FullPlayerScreen(
                viewModel = musicViewModel,
                onMinimize = { isPlayerExpanded = false },
                onLyricsToggle = { isLyricsVisible = true }
            )
        }

        // 4. Full Screen Synced Scrolling Lyrics Overlay Sheet
        AnimatedVisibility(
            visible = isPlayerExpanded && isLyricsVisible,
            enter = slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(400, easing = EaseOutCubic)
            ) + fadeIn(),
            exit = slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300, easing = EaseInCubic)
            ) + fadeOut()
        ) {
            LyricsScreen(
                viewModel = musicViewModel,
                onClose = { isLyricsVisible = false }
            )
        }
    }
}

@Composable
fun MiniPlayerBar(
    song: Song,
    isPlaying: Boolean,
    musicViewModel: MusicViewModel,
    onExpandClick: () -> Unit
) {
    val progress by musicViewModel.currentPosition.collectAsStateWithLifecycle()
    val duration by musicViewModel.duration.collectAsStateWithLifecycle()

    val progressPercent = if (duration > 0) progress.toFloat() / duration.toFloat() else 0f

    // Visual breathing indicator for background cover
    val transition = rememberInfiniteTransition(label = "mini_cover_scale")
    val scale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mini_scale"
    )

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .clickable { onExpandClick() },
        borderRadius = 20.dp,
        glowColor = AuraPink.copy(alpha = 0.3f)
    ) {
        // Progressive thin line at the bottom representing music playback
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(progressPercent)
                .height(2.dp)
                .background(Brush.horizontalGradient(colors = listOf(AuraPurple, AuraPink, AuraBlue)))
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rotating/breathing album cover
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E1A2B)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = song.artworkUri,
                    contentDescription = "Cover",
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(if (isPlaying) scale * 10f else 0f)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = song.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = song.artist,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }

            // Wave visualizer icon pulsing
            Box(modifier = Modifier.size(36.dp)) {
                AudioVisualizer(isPlaying = isPlaying)
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = { musicViewModel.playPause() }) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            IconButton(onClick = { musicViewModel.next() }) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Skip Next",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun GlassmorphicBottomBar(
    activeTab: ShellTab,
    onTabSelected: (ShellTab) -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        borderRadius = 24.dp,
        glowColor = AuraPurple.copy(alpha = 0.3f)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShellTab.entries.forEach { tab ->
                val isActive = activeTab == tab
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isActive) tab.activeIcon else tab.inactiveIcon,
                        contentDescription = tab.title,
                        tint = if (isActive) AuraPink else Color.White.copy(alpha = 0.5f),
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.title,
                        fontSize = 10.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        color = if (isActive) AuraPink else Color.White.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}
