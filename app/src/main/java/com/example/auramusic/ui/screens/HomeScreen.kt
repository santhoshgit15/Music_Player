package com.example.auramusic.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import com.example.auramusic.data.repository.Song
import com.example.auramusic.ui.viewmodel.HomeViewModel
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.ui.viewmodel.LibraryViewModel
import com.example.auramusic.theme.*

// ─────────────────────────────────────────────────────────────────
// HOME SCREEN
// WAVE logo only. Recently Played, Albums, Playlists.
// Small cards, generous whitespace. Mini-player at bottom.
// ─────────────────────────────────────────────────────────────────
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    musicViewModel: MusicViewModel,
    onNavigate: (NavKey) -> Unit
) {
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val mostPlayed     by viewModel.mostPlayed.collectAsStateWithLifecycle()
    val favoriteSongs  by viewModel.favoriteSongs.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveBackground),
        contentPadding = PaddingValues(top = 32.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // ── Logo / Header ─────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "WAVE",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WaveTextPrimary,
                    letterSpacing = 4.sp
                )
            }
        }

        // ── Section: Recently Played ──────────────────────────────
        item {
            HomeSectionHeader(title = "Recently Played") {
                // "See all" tap could navigate, no-op for now
            }
        }

        item {
            if (recentlyPlayed.isEmpty()) {
                HomeEmptyHint("Play a track to see it here.")
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(recentlyPlayed.take(12)) { index, song ->
                        HomeAlbumCard(
                            song = song,
                            onClick = {
                                musicViewModel.playSong(recentlyPlayed, index)
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }

        // ── Section: Most Played (Albums) ─────────────────────────
        item {
            HomeSectionHeader(title = "Albums") {}
        }

        item {
            if (mostPlayed.isEmpty()) {
                HomeEmptyHint("No albums yet. Scan your library.")
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(mostPlayed.take(10)) { index, song ->
                        HomeAlbumCard(
                            song = song,
                            albumLabel = song.album,
                            onClick = {
                                musicViewModel.playSong(mostPlayed, index)
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }

        // ── Section: Favorites / Playlists ───────────────────────
        item {
            HomeSectionHeader(title = "Playlists") {}
        }

        item {
            if (favoriteSongs.isEmpty()) {
                HomeEmptyHint("Heart a track to add it here.")
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(favoriteSongs.take(10)) { index, song ->
                        HomeAlbumCard(
                            song = song,
                            onClick = {
                                musicViewModel.playSong(favoriteSongs, index)
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// ── Section Header ────────────────────────────────────────────────
@Composable
private fun HomeSectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = WaveTextPrimary,
            letterSpacing = 0.5.sp
        )
        Text(
            text = "See all",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = WaveTextSecondary,
            modifier = Modifier
                .clickable { onSeeAll() }
                .padding(4.dp)
        )
    }
}

// ── Empty Hint ────────────────────────────────────────────────────
@Composable
private fun HomeEmptyHint(text: String) {
    Box(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .height(72.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = WaveTextDisabled,
            fontWeight = FontWeight.Medium
        )
    }
}

// ── Album Card — 88dp square + 2-line label ───────────────────────
@Composable
private fun HomeAlbumCard(
    song: Song,
    albumLabel: String? = null,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "card_scale"
    )

    Column(
        modifier = Modifier
            .width(90.dp)
            .scale(scale)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                pressed = true
                onClick()
            }
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(WaveSecondSurface)
        ) {
            AsyncImage(
                model = song.artworkUri,
                contentDescription = "Cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = albumLabel ?: song.title,
            color = WaveTextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
        Text(
            text = song.artist,
            color = WaveTextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }

    // Reset pressed state after a frame
    LaunchedEffect(pressed) {
        if (pressed) {
            kotlinx.coroutines.delay(150)
            pressed = false
        }
    }
}
